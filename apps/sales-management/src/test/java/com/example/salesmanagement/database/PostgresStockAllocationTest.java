package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の記録;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.先入先出の規則;
import com.example.salesmanagement.stock.domain.同時の更新;
import com.example.salesmanagement.stock.domain.呼び出し元;
import com.example.salesmanagement.stock.domain.引当;
import com.example.salesmanagement.stock.domain.引当ポリシー;
import com.example.salesmanagement.stock.domain.引当リポジトリ;
import com.example.salesmanagement.stock.domain.引当の状態;
import com.example.salesmanagement.stock.domain.引当候補の一覧;
import com.example.salesmanagement.stock.domain.引当番号;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Supplier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;

/** 本番と同じ PostgreSQL で、引当を追記だけで保存し、同時の引当で残数を超えないことを確かめる（US-32。ADR-019）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresStockAllocationTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final LocalDateTime 今 = LocalDateTime.now();

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 引当リポジトリ 引当一覧;

    @Autowired
    private TransactionTemplate 取引;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("stockallocation");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void US32_1a_候補は残数のあるロットで_残数は入庫から導く() {
        String 商品 = 食肉を登録する();
        入荷する(商品, "LOT-C1", 10, 3);
        入荷する(商品, "LOT-C2", 5, 1);

        引当候補の一覧 候補 = 引当一覧.候補を探す(new 商品コード(商品));

        assertThat(候補.候補()).extracting(c -> c.ロット().値() + ":" + c.残数().値())
                .containsExactlyInAnyOrder("LOT-C1:10", "LOT-C2:5");
    }

    @Test
    void US32_2a_2c_引当は履歴に引当で追記され_残数が減る() {
        String 商品 = 食肉を登録する();
        入荷する(商品, "LOT-A1", 10, 3);

        引当を確定する(商品, 4);

        assertThat(jdbc.queryForList(
                "SELECT h.\"移動区分\" || ':' || h.\"移動数量\" || ':' || h.\"ロット内連番\" FROM \"入出庫履歴データ\" h "
                        + "JOIN \"在庫ロット\" l ON l.\"ID\" = h.\"在庫ロットID\" WHERE l.\"商品コード\" = ? "
                        + "ORDER BY h.\"ロット内連番\"", String.class, 商品))
                .containsExactly("入荷入庫:10:1", "引当:4:2");
        assertThat(残数(商品, "LOT-A1")).isEqualTo(6);
    }

    @Test
    void US32_2b_期限の早いロットを使い切り_次のロットへまたがる() {
        String 商品 = 食肉を登録する();
        入荷する(商品, "LOT-B1", 3, 2);
        入荷する(商品, "LOT-B2", 9, 5);

        引当を確定する(商品, 7);

        assertThat(残数(商品, "LOT-B1")).isZero();
        assertThat(残数(商品, "LOT-B2")).isEqualTo(5);
        assertThat(引当一覧.候補を探す(new 商品コード(商品)).候補()).extracting(c -> c.ロット().値())
                .containsExactly("LOT-B2");
    }

    @Test
    void US32_3a_5a_出庫と取消は履歴に追記され_状態を復元できる() {
        String 商品 = 食肉を登録する();
        入荷する(商品, "LOT-S1", 10, 3);
        引当 出す = 引当を確定する(商品, 4);
        引当 戻す = 引当を確定する(商品, 2);

        取引.executeWithoutResult(s -> 引当一覧.出庫を記録する(出す.出庫する(), 今));
        取引.executeWithoutResult(s -> 引当一覧.取消を記録する(戻す.取り消す(), 今));

        assertThat(引当一覧.探す(出す.番号())).get().extracting(引当::状態).isEqualTo(引当の状態.出庫済);
        assertThat(引当一覧.探す(戻す.番号())).get().extracting(引当::状態).isEqualTo(引当の状態.取消);
        assertThat(残数(商品, "LOT-S1")).isEqualTo(6);
    }

    @Test
    void US32_履歴は追記だけで_アプリケーションの接続では書き換えられない() {
        String 商品 = 食肉を登録する();
        入荷する(商品, "LOT-RO", 10, 3);
        引当を確定する(商品, 1);

        for (String 表 : new String[] {"引当データ", "引当明細データ", "入出庫履歴データ"}) {
            assertThatThrownBy(() -> jdbc.update("UPDATE \"" + 表 + "\" SET \"更新者\" = 'x'"))
                    .rootCause().hasMessageContaining("permission denied");
            assertThatThrownBy(() -> jdbc.update("DELETE FROM \"" + 表 + "\""))
                    .rootCause().hasMessageContaining("permission denied");
        }
    }

    @Test
    void US32_7a_7b_同じロットへの同時の引当で_残数を超えて引き当てない() throws Exception {
        String 商品 = 食肉を登録する();
        入荷する(商品, "LOT-X1", 10, 3);
        // 採番の行ロックは、取引の終わりまで残り、引当を直列にする。ここでは、一意制約そのものを確かめるため、番号を先に取る。
        引当番号 先の番号 = 取引.execute(s -> 引当一覧.引当番号を採番する(今日));
        引当番号 後の番号 = 取引.execute(s -> 引当一覧.引当番号を採番する(今日));
        CountDownLatch 先の記録後 = new CountDownLatch(1);
        CountDownLatch 先の取引を閉じる = new CountDownLatch(1);

        var 認証 = SecurityContextHolder.getContext();
        CompletableFuture<Object> 先 = CompletableFuture.supplyAsync(() -> 別のスレッドで(認証, () -> 取引.execute(s -> {
            引当を確定して記録する(商品, 8, 先の番号);
            先の記録後.countDown();
            待つ(先の取引を閉じる);
            return "先";
        })));
        assertThat(先の記録後.await(10, TimeUnit.SECONDS)).isTrue();
        CompletableFuture<Object> 後 = CompletableFuture.supplyAsync(() -> 別のスレッドで(認証, () -> 取引.execute(s -> {
            引当を確定して記録する(商品, 8, 後の番号);
            return "後";
        })));
        assertThat(ロック待ちになる()).as("後の引当が、先の書き込みを待つ").isTrue();
        先の取引を閉じる.countDown();

        先.get(20, TimeUnit.SECONDS);
        assertThatThrownBy(() -> 後.get(20, TimeUnit.SECONDS))
                .isInstanceOf(ExecutionException.class)
                .hasCauseInstanceOf(同時の更新.class);
        assertThat(残数(商品, "LOT-X1")).isEqualTo(2);
    }

    @Test
    void US32_2b_5と5のロットを10で引き当てると_両方が0になり_次の引当は不足になる() {
        String 商品 = 食肉を登録する();
        入荷する(商品, "LOT-E1", 5, 2);
        入荷する(商品, "LOT-E2", 5, 4);

        引当を確定する(商品, 10);

        assertThat(残数(商品, "LOT-E1")).isZero();
        assertThat(残数(商品, "LOT-E2")).isZero();
        assertThat(引当一覧.候補を探す(new 商品コード(商品)).候補()).isEmpty();
        assertThat(引当ポリシー.引き当てる(先入先出の規則.候補を選ぶ(引当一覧.候補を探す(new 商品コード(商品)), 今日), 1)
                .不足数量()).isEqualTo(1);
    }

    @Test
    void US32_3a_5a_出庫と取消の続きは_明細ごとに1行を追記し_取消なら両方のロットの残数が戻る() {
        String 商品 = 食肉を登録する();
        入荷する(商品, "LOT-F1", 4, 2);
        入荷する(商品, "LOT-F2", 6, 4);
        引当 出す = 引当を確定する(商品, 7);
        引当 戻す = 引当を確定する(商品, 3);

        取引.executeWithoutResult(s -> 引当一覧.出庫を記録する(出す.出庫する(), 今));
        取引.executeWithoutResult(s -> 引当一覧.取消を記録する(戻す.取り消す(), 今));

        assertThat(履歴の行数(商品, "出庫")).as("出庫は、引当の明細（2 ロット）ごとに 1 行").isEqualTo(2);
        assertThat(履歴の行数(商品, "引当取消")).as("取消は、引当の明細（1 ロット）ごとに 1 行").isEqualTo(1);
        assertThat(残数(商品, "LOT-F1")).isZero();
        assertThat(残数(商品, "LOT-F2")).isEqualTo(3);
    }

    private int 履歴の行数(String 商品, String 区分) {
        Integer 行数 = jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"入出庫履歴データ\" h JOIN \"在庫ロット\" l ON l.\"ID\" = h.\"在庫ロットID\" "
                        + "WHERE l.\"商品コード\" = ? AND h.\"移動区分\" = ?", Integer.class, 商品, 区分);
        return 行数 == null ? 0 : 行数;
    }

    private static <T> T 別のスレッドで(SecurityContext 認証, Supplier<T> 処理) {
        SecurityContextHolder.setContext(認証);
        try {
            return 処理.get();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private boolean ロック待ちになる() {
        for (int i = 0; i < 150; i++) {
            Integer 待ち = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM pg_stat_activity "
                            + "WHERE wait_event_type = 'Lock' AND datname = current_database()",
                    Integer.class);
            if (待ち != null && 待ち > 0) {
                return true;
            }
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(100));
        }
        return false;
    }

    private void 待つ(CountDownLatch 合図) {
        try {
            合図.await(20, TimeUnit.SECONDS);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
    }

    private 引当 引当を確定する(String 商品, int 数量) {
        return 取引.execute(s -> 引当を確定して記録する(商品, 数量, 引当一覧.引当番号を採番する(今日)));
    }

    private 引当 引当を確定して記録する(String 商品, int 数量, 引当番号 番号) {
        var 候補 = 先入先出の規則.候補を選ぶ(引当一覧.候補を探す(new 商品コード(商品)), 今日);
        引当 確定済み = 引当.確定する(
                番号, new 商品コード(商品), new 呼び出し元("出庫指示", "SHIP-1"),
                引当ポリシー.引き当てる(候補, 数量));
        引当一覧.記録する(確定済み, 今);
        return 確定済み;
    }

    private int 残数(String 商品, String ロット) {
        return 引当一覧.候補を探す(new 商品コード(商品)).候補().stream()
                .filter(c -> c.ロット().equals(new ロット番号(ロット)))
                .mapToInt(c -> c.残数().値()).findFirst().orElse(0);
    }

    private void 入荷する(String 商品, String ロット, int 数量, int 期限までの日数) {
        入荷記録.記録する(new 入荷の入力(
                仕入先(), new 商品コード(商品), 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット,
                "FACTORY-COLD"));
    }

    private String 仕入先() {
        String コード = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '引当テストの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", コード);
        return コード;
    }

    private String 食肉を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("引当テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
