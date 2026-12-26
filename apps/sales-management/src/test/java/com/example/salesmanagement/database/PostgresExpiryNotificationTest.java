package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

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
import com.example.salesmanagement.shared.排他の空間;
import com.example.salesmanagement.stock.application.引当の依頼;
import com.example.salesmanagement.stock.datasource.期限通知データソース;
import com.example.salesmanagement.stock.application.引当の記録;
import com.example.salesmanagement.stock.application.期限の確認;
import com.example.salesmanagement.stock.domain.ロットの鍵;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.呼び出し元;
import com.example.salesmanagement.stock.domain.期限の状態;
import com.example.salesmanagement.stock.domain.期限の通知;
import com.example.salesmanagement.stock.domain.期限の閾値の設定;
import com.example.salesmanagement.stock.domain.期限通知リポジトリ;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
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

/** 本番と同じ PostgreSQL で、期限の通知が、状態が変わったときだけ 1 回だけ追記されることを確かめる（US-35。Bolt 98-1）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresExpiryNotificationTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final String 期限間近 = "期限間近";
    private static final String 期限切れ = "期限切れ";
    private static JdbcTemplate owner;

    @Autowired
    private 期限の確認 確認;

    @Autowired
    private 期限通知リポジトリ 通知履歴;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 引当の記録 引当記録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private TransactionTemplate 取引;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("expirynotice");
        owner = SalesDatabase.所有者のJdbc(url);
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void US35_9b_閾値の初期値は_冷蔵2_冷凍30_常温7() {
        期限の閾値の設定 設定 = 通知履歴.閾値を読む();

        assertThat(設定.日数(温度帯.冷蔵)).isEqualTo(2);
        assertThat(設定.日数(温度帯.冷凍)).isEqualTo(30);
        assertThat(設定.日数(温度帯.常温)).isEqualTo(7);
    }

    @Test
    void US35_9a_9c_閾値以下のロットだけを_状態つきで通知する() {
        商品コード 冷蔵 = 商品(温度帯.冷蔵);
        商品コード 冷凍 = 商品(温度帯.冷凍);
        入荷する(冷蔵, "LOT-N1", 5, 2);
        入荷する(冷蔵, "LOT-N2", 5, 3);
        入荷する(冷凍, "LOT-N3", 5, 30);
        入荷する(冷凍, "LOT-N4", 5, 31);

        確認.今日の状態を調べて通知する();

        assertThat(通知(冷蔵, "LOT-N1")).containsExactly(期限間近);
        assertThat(通知(冷蔵, "LOT-N2")).as("冷蔵の 3 日前は、まだ期限内").isEmpty();
        assertThat(通知(冷凍, "LOT-N3")).containsExactly(期限間近);
        assertThat(通知(冷凍, "LOT-N4")).isEmpty();
    }

    @Test
    void US35_9d_ジョブを2回流しても_通知は増えない() {
        商品コード 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-R1", 5, 1);

        確認.今日の状態を調べて通知する();
        int 二回目 = 確認.今日の状態を調べて通知する();

        assertThat(二回目).as("2 回目は、新しく通知するものが無い").isZero();
        assertThat(通知(商品, "LOT-R1")).hasSize(1);
    }

    @Test
    void US35_9c_状態が変われば_もう一度通知する() {
        商品コード 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-S1", 5, 1);
        確認.今日の状態を調べて通知する();

        owner.update("UPDATE \"在庫ロット\" SET \"期限\" = ? WHERE \"商品コード\" = ? AND \"ロット番号\" = 'LOT-S1'",
                今日.minusDays(1), 商品.値());
        確認.今日の状態を調べて通知する();

        assertThat(通知(商品, "LOT-S1")).containsExactlyInAnyOrder(期限間近, 期限切れ);
    }

    @Test
    void 残数が0のロットは_通知しない() {
        商品コード 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-Z1", 5, 1);
        引当記録.引当を求める(new 引当の依頼(商品, 5, new 呼び出し元("出庫指示", "SHIP-Z1")));

        確認.今日の状態を調べて通知する();

        assertThat(通知(商品, "LOT-Z1")).isEmpty();
    }

    @Test
    void US35_9d_同時に流しても_同じ通知は1件だけ() throws Exception {
        商品コード 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-P1", 5, 1);
        SecurityContext 認証 = SecurityContextHolder.getContext();

        List<CompletableFuture<Integer>> 流す = new ArrayList<>();
        for (int 回 = 0; 回 < 6; 回++) {
            流す.add(CompletableFuture.supplyAsync(() -> {
                SecurityContextHolder.setContext(認証);
                return 確認.今日の状態を調べて通知する();
            }));
        }
        for (CompletableFuture<Integer> 結果 : 流す) {
            結果.get(60, TimeUnit.SECONDS);
        }

        assertThat(通知(商品, "LOT-P1")).as("6 つが同時に流れても、通知は 1 件").hasSize(1);
    }

    @Test
    void 同時に同じ通知を追記した側も_同じ取引で続けて追記できる() throws Exception {
        商品コード 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-C1", 5, 1);
        入荷する(商品, "LOT-C2", 5, 1);
        期限の通知 同じ = 通知を作る(商品, "LOT-C1");
        期限の通知 別 = 通知を作る(商品, "LOT-C2");

        List<Boolean> 後の結果 = 先が書いた後に同じ組を書かせる(
                () -> 通知履歴.追記する(同じ), () -> List.of(通知履歴.追記する(同じ), 通知履歴.追記する(別)));

        assertThat(後の結果).as("同じ組は追記されず、別の組は同じ取引で追記される").containsExactly(false, true);
    }

    @Test
    void 同時に同じ既読を追記した側も_同じ取引で続けて追記できる() throws Exception {
        商品コード 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-C3", 5, 1);
        入荷する(商品, "LOT-C4", 5, 1);
        通知履歴.追記する(通知を作る(商品, "LOT-C3"));
        通知履歴.追記する(通知を作る(商品, "LOT-C4"));
        long 一つ目 = 通知ID(商品, "LOT-C3");
        long 二つ目 = 通知ID(商品, "LOT-C4");

        List<Boolean> 後の結果 = 先が書いた後に同じ組を書かせる(
                () -> 通知履歴.既読にする(一つ目, "reader"),
                () -> List.of(通知履歴.既読にする(一つ目, "reader"), 通知履歴.既読にする(二つ目, "reader")));

        assertThat(後の結果).as("同じ組は追記されず、別の組は同じ取引で追記される").containsExactly(false, true);
    }

    @Test
    void 閾値を押さえている間_別の取引が閾値を押さえようとすると待つ() throws Exception {
        SecurityContext 認証 = SecurityContextHolder.getContext();
        CountDownLatch 押さえた = new CountDownLatch(1);
        CountDownLatch 手放す = new CountDownLatch(1);
        try (ExecutorService 実行 = Executors.newFixedThreadPool(2)) {
            Future<?> 先 = 実行.submit(() -> {
                SecurityContextHolder.setContext(認証);
                取引.executeWithoutResult(状態 -> {
                    通知履歴.閾値を押さえて読む();
                    押さえた.countDown();
                    待つ(手放す);
                });
            });
            assertThat(押さえた.await(30, TimeUnit.SECONDS)).isTrue();
            Future<?> 後 = 実行.submit(() -> {
                SecurityContextHolder.setContext(認証);
                取引.executeWithoutResult(状態 -> 通知履歴.閾値を押さえて読む());
            });
            ロック待ちが始まるまで待つ();
            assertThat(後.isDone()).as("先がコミットするまで、後は待つ").isFalse();
            手放す.countDown();
            先.get(30, TimeUnit.SECONDS);
            後.get(30, TimeUnit.SECONDS);
        }
    }

    @Test
    void 日次ジョブの排他は_取引の間だけ1本に限り_取引が終われば取り直せる() throws Exception {
        SecurityContext 認証 = SecurityContextHolder.getContext();
        CountDownLatch 取った = new CountDownLatch(1);
        CountDownLatch 手放す = new CountDownLatch(1);
        try (ExecutorService 実行 = Executors.newFixedThreadPool(2)) {
            Future<Boolean> 先 = 実行.submit(() -> {
                SecurityContextHolder.setContext(認証);
                return 取引.execute(状態 -> {
                    boolean 取れた = 通知履歴.日次ジョブの排他を取る();
                    取った.countDown();
                    待つ(手放す);
                    return 取れた;
                });
            });
            assertThat(取った.await(30, TimeUnit.SECONDS)).isTrue();
            Future<Boolean> 後 = 実行.submit(() -> 取引.execute(状態 -> 通知履歴.日次ジョブの排他を取る()));
            assertThat(後.get(30, TimeUnit.SECONDS)).as("先が持っている間は、取れない（待たずに false）").isFalse();
            手放す.countDown();
            assertThat(先.get(30, TimeUnit.SECONDS)).isTrue();
        }
        Boolean 取り直せた = 取引.execute(状態 -> 通知履歴.日次ジョブの排他を取る());
        assertThat(取り直せた).as("先の取引が終われば、取り直せる").isTrue();
    }
    @Test
    void 企画の操作が同じ鍵の番号を持っていても_日次ジョブの排他は取れる() throws Exception {
        SecurityContext 認証 = SecurityContextHolder.getContext();
        CountDownLatch 取った = new CountDownLatch(1);
        CountDownLatch 手放す = new CountDownLatch(1);
        try (ExecutorService 実行 = Executors.newFixedThreadPool(2)) {
            Future<Boolean> 企画 = 実行.submit(() -> {
                SecurityContextHolder.setContext(認証);
                return 取引.execute(状態 -> {
                    jdbc.queryForList("SELECT pg_advisory_xact_lock(?, ?)", 排他の空間.企画の操作.値(), 期限通知データソース.期限の確認の鍵);
                    取った.countDown();
                    待つ(手放す);
                    return true;
                });
            });
            assertThat(取った.await(30, TimeUnit.SECONDS)).isTrue();
            Future<Boolean> 日次 = 実行.submit(() -> 取引.execute(状態 -> 通知履歴.日次ジョブの排他を取る()));
            assertThat(日次.get(30, TimeUnit.SECONDS)).as("空間が違えば、同じ鍵の番号でも止まらない").isTrue();
            手放す.countDown();
            assertThat(企画.get(30, TimeUnit.SECONDS)).isTrue();
        }
    }

    /**
     * 先の取引が書いてコミットする前に、後の取引が同じ組を書く（一意制約の待ちになる）。先がコミットしたあと、
     * 後の取引は、同じ取引の中で続けて書く。後の取引の結果を返す。
     */
    private List<Boolean> 先が書いた後に同じ組を書かせる(
            java.util.function.BooleanSupplier 先の書き込み, java.util.function.Supplier<List<Boolean>> 後の書き込み)
            throws Exception {
        SecurityContext 認証 = SecurityContextHolder.getContext();
        CountDownLatch 先が書いた = new CountDownLatch(1);
        CountDownLatch 先がコミットする = new CountDownLatch(1);
        try (ExecutorService 実行 = Executors.newFixedThreadPool(2)) {
            Future<Boolean> 先 = 実行.submit(() -> {
                SecurityContextHolder.setContext(認証);
                return 取引.execute(状態 -> {
                    boolean 書けた = 先の書き込み.getAsBoolean();
                    先が書いた.countDown();
                    待つ(先がコミットする);
                    return 書けた;
                });
            });
            assertThat(先が書いた.await(30, TimeUnit.SECONDS)).isTrue();
            Future<List<Boolean>> 後 = 実行.submit(() -> {
                SecurityContextHolder.setContext(認証);
                return 取引.execute(状態 -> 後の書き込み.get());
            });
            ロック待ちが始まるまで待つ();
            先がコミットする.countDown();
            assertThat(先.get(30, TimeUnit.SECONDS)).isTrue();
            return 後.get(30, TimeUnit.SECONDS);
        }
    }

    /** 後の取引が、先の取引のロックを待ち始めたことを、DB の待ち状況で確かめる（固定の時間は待たない）。 */
    private void ロック待ちが始まるまで待つ() {
        long 期限 = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
        boolean 待っている = false;
        while (!待っている && System.nanoTime() < 期限) {
            Integer 件数 = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM pg_stat_activity "
                            + "WHERE wait_event_type = 'Lock' AND datname = current_database()",
                    Integer.class);
            待っている = 件数 != null && 件数 > 0;
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(20));
        }
        assertThat(待っている).as("後の取引が、ロックを待ち始めた").isTrue();
    }

    private static void 待つ(CountDownLatch 合図) {
        try {
            合図.await(30, TimeUnit.SECONDS);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
    }

    private static 期限の通知 通知を作る(商品コード 商品, String ロット) {
        return new 期限の通知(new ロットの鍵(商品, new ロット番号(ロット)), 期限の状態.期限間近, 今日);
    }

    private long 通知ID(商品コード 商品, String ロット) {
        Long ID = jdbc.queryForObject("SELECT n.\"ID\" FROM \"期限通知データ\" n JOIN \"在庫ロット\" l ON l.\"ID\" = n.\"在庫ロットID\" "
                + "WHERE l.\"商品コード\" = ? AND l.\"ロット番号\" = ?", Long.class, 商品.値(), ロット);
        return Objects.requireNonNull(ID);
    }
    private List<String> 通知(商品コード 商品, String ロット) {
        return jdbc.queryForList("SELECT n.\"状態\" FROM \"期限通知データ\" n JOIN \"在庫ロット\" l ON l.\"ID\" = n.\"在庫ロットID\" "
                + "WHERE l.\"商品コード\" = ? AND l.\"ロット番号\" = ?", String.class, 商品.値(), ロット);
    }

    private void 入荷する(商品コード 商品, String ロット, int 数量, int 期限までの日数) {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '期限通知テストの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", 仕入先);
        入荷記録.記録する(new 入荷の入力(
                仕入先, 商品, 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット, "FACTORY-COLD"));
    }

    private 商品コード 商品(温度帯 温度) {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("期限通知テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード();
    }
}
