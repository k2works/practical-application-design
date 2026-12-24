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
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の記録;
import com.example.salesmanagement.stock.application.引当の依頼;
import com.example.salesmanagement.stock.application.引当の記録;
import com.example.salesmanagement.stock.domain.ロットの鍵;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.同時の更新;
import com.example.salesmanagement.stock.domain.呼び出し元;
import com.example.salesmanagement.stock.domain.引当リポジトリ;
import com.example.salesmanagement.stock.domain.差異理由;
import com.example.salesmanagement.stock.domain.帳簿の一覧;
import com.example.salesmanagement.stock.domain.数えた結果;
import com.example.salesmanagement.stock.domain.数えた結果の一覧;
import com.example.salesmanagement.stock.domain.棚卸;
import com.example.salesmanagement.stock.domain.棚卸リポジトリ;
import com.example.salesmanagement.stock.domain.棚卸の確定;
import com.example.salesmanagement.stock.domain.保管場所;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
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

/** 本番と同じ PostgreSQL で、棚卸を追記だけで保存し、残数が実数に等しくなることを確かめる（US-33。Bolt 96-2）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresStockStocktakeTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final String 冷蔵庫 = "FACTORY-COLD";
    private static final String 冷凍庫 = "FACTORY-FREEZE";

    @Autowired
    private 棚卸リポジトリ 棚卸一覧;

    @Autowired
    private 引当リポジトリ 引当一覧;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 引当の記録 引当記録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private TransactionTemplate 取引;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("stockstocktake");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void US33_1a_帳簿は_保管場所の残数が1以上のロットを_期限の早い順に返す() {
        商品コード 商品 = 食肉を登録する();
        入荷する(商品, "LOT-S2", 5, 9, 冷凍庫);
        入荷する(商品, "LOT-S1", 7, 3, 冷凍庫);
        入荷する(商品, "LOT-S3", 4, 1, 冷蔵庫);

        帳簿の一覧 帳簿 = 棚卸一覧.帳簿を探す(new 保管場所(冷凍庫));

        assertThat(帳簿.行()).filteredOn(行 -> 行.ロット().商品().equals(商品))
                .extracting(行 -> 行.ロット().ロット().値() + ":" + 行.残数()).containsExactly("LOT-S1:7", "LOT-S2:5");
    }

    @Test
    void US33_2b_確定すると_差異の分を追記し_残数が実数に等しくなる_差異0は追記しない() {
        商品コード 商品 = 食肉を登録する();
        入荷する(商品, "LOT-D1", 10, 5, 冷蔵庫);
        入荷する(商品, "LOT-D2", 6, 6, 冷蔵庫);
        入荷する(商品, "LOT-D3", 3, 7, 冷蔵庫);
        棚卸 棚卸 = 棚卸を開始する(冷蔵庫);
        帳簿の一覧 帳簿 = 棚卸一覧.帳簿を探す(new 保管場所(冷蔵庫));

        棚卸の確定 確定 = 棚卸.確定する(帳簿, 数えた結果の一覧(商品, 帳簿,
                数える("LOT-D1", 7, 差異理由.破損), 数える("LOT-D2", 6, null), 数える("LOT-D3", 5, 差異理由.数え違い)), 今日);
        取引.executeWithoutResult(s -> 棚卸一覧.確定を記録する(確定, LocalDateTime.now()));

        assertThat(残数(商品, "LOT-D1")).isEqualTo(7);
        assertThat(残数(商品, "LOT-D2")).isEqualTo(6);
        assertThat(残数(商品, "LOT-D3")).isEqualTo(5);
        assertThat(履歴の行数(棚卸, "棚卸減")).isEqualTo(1);
        assertThat(履歴の行数(棚卸, "棚卸増")).isEqualTo(1);
        assertThat(棚卸一覧.確定済みか(棚卸.番号())).isTrue();
        assertThat(棚卸一覧.確定を探す(棚卸.番号())).get().satisfies(読み戻し -> {
            assertThat(読み戻し.明細().明細()).filteredOn(明細 -> 明細.ロット().商品().equals(商品)).hasSize(3);
            assertThat(読み戻し.調整().調整()).hasSize(2);
        });
    }

    @Test
    void US33_3a_期限切れのロットを廃棄すると_全量が廃棄で追記され_残数は0になる() {
        商品コード 商品 = 食肉を登録する();
        入荷する(商品, "LOT-X1", 6, 1, 冷蔵庫);
        棚卸 棚卸 = 棚卸を開始する(冷蔵庫);
        帳簿の一覧 帳簿 = 棚卸一覧.帳簿を探す(new 保管場所(冷蔵庫));
        LocalDate 切れた日 = 今日.plusDays(3);

        棚卸の確定 確定 = 棚卸.確定する(帳簿, 数えた結果の一覧(商品, 帳簿, 廃棄する("LOT-X1")), 切れた日);
        取引.executeWithoutResult(s -> 棚卸一覧.確定を記録する(確定, LocalDateTime.now()));

        assertThat(残数(商品, "LOT-X1")).isZero();
        assertThat(履歴の行数(棚卸, "廃棄")).isEqualTo(1);
    }

    @Test
    void US33_2c_同じ棚卸の確定は_二度目を断る() {
        商品コード 商品 = 食肉を登録する();
        入荷する(商品, "LOT-T1", 10, 5, 冷蔵庫);
        棚卸 棚卸 = 棚卸を開始する(冷蔵庫);
        棚卸の確定 確定 = 確定を作る(棚卸, 商品, 8);
        取引.executeWithoutResult(s -> 棚卸一覧.確定を記録する(確定, LocalDateTime.now()));

        assertThatThrownBy(() -> 取引.executeWithoutResult(s -> 棚卸一覧.確定を記録する(確定, LocalDateTime.now())))
                .isInstanceOf(同時の更新.class);
        assertThat(残数(商品, "LOT-T1")).as("二度目は追記されない").isEqualTo(8);
    }

    @Test
    void US33_2c_同じ棚卸の確定が同時に来ても_1回だけ記録される() throws Exception {
        商品コード 商品 = 食肉を登録する();
        入荷する(商品, "LOT-P1", 10, 5, 冷蔵庫);
        棚卸 棚卸 = 棚卸を開始する(冷蔵庫);
        棚卸の確定 確定 = 確定を作る(棚卸, 商品, 6);
        SecurityContext 認証 = SecurityContextHolder.getContext();

        CompletableFuture<Boolean> 一 = CompletableFuture.supplyAsync(() -> 成功したか(認証, 確定));
        CompletableFuture<Boolean> 二 = CompletableFuture.supplyAsync(() -> 成功したか(認証, 確定));

        boolean 一つ目 = 一.get(30, TimeUnit.SECONDS);
        boolean 二つ目 = 二.get(30, TimeUnit.SECONDS);
        assertThat(List.of(一つ目, 二つ目)).containsExactlyInAnyOrder(true, false);
        assertThat(残数(商品, "LOT-P1")).isEqualTo(6);
        assertThat(履歴の行数(棚卸, "棚卸減")).isEqualTo(1);
    }

    @Test
    void US33_2d_開始のあとで残数が動いたロットは_確定を断り_何も記録しない() {
        商品コード 商品 = 食肉を登録する();
        入荷する(商品, "LOT-M1", 10, 5, 冷蔵庫);
        入荷する(商品, "LOT-M2", 10, 6, 冷蔵庫);
        棚卸 棚卸 = 棚卸を開始する(冷蔵庫);
        帳簿の一覧 帳簿 = 棚卸一覧.帳簿を探す(new 保管場所(冷蔵庫));
        var 数えた = 数えた結果の一覧(商品, 帳簿, 数える("LOT-M1", 9, 差異理由.破損), 数える("LOT-M2", 8, 差異理由.紛失));
        棚卸の確定 確定 = 棚卸.確定する(帳簿, 数えた, 今日);
        引当記録.引当を求める(new 引当の依頼(商品, 3, new 呼び出し元("出庫指示", "SHIP-M")));

        assertThatThrownBy(() -> 取引.executeWithoutResult(s -> 棚卸一覧.確定を記録する(確定, LocalDateTime.now())))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("動き");
        assertThat(棚卸一覧.確定済みか(棚卸.番号())).as("取引ごと巻き戻る").isFalse();
        assertThat(履歴の行数(棚卸, "棚卸減")).isZero();
        assertThat(残数(商品, "LOT-M1")).as("引当だけが効いている").isEqualTo(7);
        assertThat(残数(商品, "LOT-M2")).isEqualTo(10);
    }

    private 棚卸の確定 確定を作る(棚卸 棚卸, 商品コード 商品, int 実数) {
        帳簿の一覧 帳簿 = 棚卸一覧.帳簿を探す(new 保管場所(冷蔵庫));
        String ロット = 帳簿.行().stream().filter(行 -> 行.ロット().商品().equals(商品)).findFirst().orElseThrow()
                .ロット().ロット().値();
        return 棚卸.確定する(帳簿, 数えた結果の一覧(商品, 帳簿, 数える(ロット, 実数, 差異理由.数え違い)), 今日);
    }

    private boolean 成功したか(SecurityContext 認証, 棚卸の確定 確定) {
        SecurityContextHolder.setContext(認証);
        try {
            取引.executeWithoutResult(s -> 棚卸一覧.確定を記録する(確定, LocalDateTime.now()));
            return true;
        } catch (業務ルール違反 _) {
            return false;
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private 棚卸 棚卸を開始する(String 場所) {
        棚卸 開始した = 棚卸.開始する(棚卸一覧.棚卸番号を採番する(今日), new 保管場所(場所), 今日);
        取引.executeWithoutResult(s -> 棚卸一覧.開始を記録する(開始した));
        return 開始した;
    }

    /** 帳簿のうち、この商品のロットだけを、記載の順に、数えた結果にする（ほかのテストの商品は数えない）。 */
    private 数えた結果の一覧 数えた結果の一覧(商品コード 商品, 帳簿の一覧 帳簿, 数えた結果... 指定) {
        List<数えた結果> 結果 = new java.util.ArrayList<>();
        for (var 行 : 帳簿.行()) {
            if (!行.ロット().商品().equals(商品)) {
                結果.add(new 数えた結果(行.ロット(), 行.残数(), 行.残数(), null, null, false));
                continue;
            }
            数えた結果 該当 = java.util.Arrays.stream(指定)
                    .filter(一つ -> 一つ.ロット().ロット().equals(行.ロット().ロット())).findFirst().orElseThrow();
            結果.add(new 数えた結果(行.ロット(), 行.残数(), 該当.実数(), 該当.理由(), 該当.備考(), 該当.廃棄()));
        }
        return new 数えた結果の一覧(結果);
    }

    private static 数えた結果 数える(String ロット, Integer 実数, 差異理由 理由) {
        return new 数えた結果(鍵(ロット), 0, 実数, 理由, null, false);
    }

    private static 数えた結果 廃棄する(String ロット) {
        return new 数えた結果(鍵(ロット), 0, null, null, null, true);
    }

    private static ロットの鍵 鍵(String ロット) {
        return new ロットの鍵(new 商品コード("P0000001"), new ロット番号(ロット));
    }

    private int 残数(商品コード 商品, String ロット) {
        return 引当一覧.候補を探す(商品).候補().stream()
                .filter(候補 -> 候補.ロット().equals(new ロット番号(ロット)))
                .mapToInt(候補 -> 候補.残数().値()).findFirst().orElse(0);
    }

    private Integer 履歴の行数(棚卸 棚卸, String 区分) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM \"入出庫履歴データ\" h JOIN \"棚卸データ\" s ON s.\"ID\" = h.\"棚卸ID\" "
                + "WHERE s.\"棚卸番号\" = ? AND h.\"移動区分\" = ?", Integer.class, 棚卸.番号().値(), 区分);
    }

    private void 入荷する(商品コード 商品, String ロット, int 数量, int 期限までの日数, String 場所) {
        入荷記録.記録する(new 入荷の入力(
                仕入先(), 商品, 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット, 場所));
    }

    private String 仕入先() {
        String コード = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '棚卸テストの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", コード);
        return コード;
    }

    private 商品コード 食肉を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("棚卸テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード();
    }
}
