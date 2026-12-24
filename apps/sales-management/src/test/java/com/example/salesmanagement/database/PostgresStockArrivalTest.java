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
import com.example.salesmanagement.stock.domain.受領区分;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、入荷を 1 つの取引で記録し、追記だけの表を守る（US-30。ADR-016 の在庫の入口）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresStockArrivalTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Value("${spring.datasource.url}")
    private String 専用のURL;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("stockarrival");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 受領した入荷は_入荷とロットと入庫の履歴を1つの取引で記録する() {
        String 商品 = 食肉を登録する();

        var 結果 = 入荷記録.記録する(ロットを指定する(入力(商品, 10, 10, 今日.plusDays(7), null), "LOT-A1"));

        assertThat(結果.入荷().受領区分()).isEqualTo(受領区分.受領);
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"入荷データ\" WHERE \"商品コード\" = ?", Integer.class, 商品)).isEqualTo(1);
        assertThat(jdbc.queryForMap(
                "SELECT \"ロット番号\", \"在庫区分\", \"温度帯\"::text AS 温度帯, \"期限\" FROM \"在庫ロット\" WHERE \"商品コード\" = ?",
                商品))
                .containsEntry("ロット番号", "LOT-A1").containsEntry("在庫区分", "原料").containsEntry("温度帯", "冷蔵");
        assertThat(jdbc.queryForMap(
                "SELECT h.\"移動区分\", h.\"移動数量\" FROM \"入出庫履歴データ\" h "
                        + "JOIN \"在庫ロット\" l ON l.\"ID\" = h.\"在庫ロットID\" WHERE l.\"商品コード\" = ?", 商品))
                .containsEntry("移動区分", "入荷入庫").containsEntry("移動数量", 10);
    }

    @Test
    void ロット番号が空なら_採番マスタで発番する() {
        String 商品 = 食肉を登録する();

        入荷記録.記録する(入力(商品, 5, 5, 今日.plusDays(3), null));

        assertThat(jdbc.queryForObject(
                "SELECT \"ロット番号\" FROM \"在庫ロット\" WHERE \"商品コード\" = ?", String.class, 商品))
                .startsWith("LOT");
    }

    @Test
    void 不受領は入荷だけ記録し_ロットと履歴は作らない() {
        String 商品 = 食肉を登録する();

        var 結果 = 入荷記録.記録する(入力(商品, 5, 0, null, "期限切れのため"));

        assertThat(結果.在庫ロット()).isEmpty();
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"入荷データ\" WHERE \"商品コード\" = ?", Integer.class, 商品)).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"在庫ロット\" WHERE \"商品コード\" = ?", Integer.class, 商品)).isZero();
    }

    @Test
    void 同じ商品の同じロット番号は拒否し_入荷も残さない() {
        String 商品 = 食肉を登録する();
        入荷記録.記録する(ロットを指定する(入力(商品, 10, 10, 今日.plusDays(7), null), "LOT-DUP"));

        var 二度目 = ロットを指定する(入力(商品, 10, 10, 今日.plusDays(7), null), "LOT-DUP");
        assertThatThrownBy(() -> 入荷記録.記録する(二度目))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("ロット番号");

        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"入荷データ\" WHERE \"商品コード\" = ?", Integer.class, 商品)).isEqualTo(1);
    }

    @Test
    void 入荷は監査ログに残り_備考に個人情報は入らない() {
        String 商品 = 食肉を登録する();

        var 結果 = 入荷記録.記録する(ロットを指定する(入力(商品, 10, 6, 今日.plusDays(7), "箱の破損"), "LOT-AUD"));

        String 備考 = jdbc.queryForObject(
                "SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = '入荷データ' AND \"レコードID\" = ?",
                String.class, 結果.入荷().番号().値());
        assertThat(備考).contains("受入 6 / 入荷 10").contains("一部受領");
    }

    @Test
    void 登録のない仕入先は断る() {
        String 商品 = 食肉を登録する();
        var 入力 = 入力(商品, 10, 10, 今日.plusDays(7), null);
        var 不明 = new 入荷の入力(
                "NO-SUCH", 入力.商品コード(), 入力.入荷日(), 入力.入荷数量(), 入力.受入数量(), 入力.期限(), 入力.理由(),
                null, 入力.保管場所コード());
        assertThatThrownBy(() -> 入荷記録.記録する(不明))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("仕入先");
    }

    @Test
    void 在庫を管理しない商品は入荷できない() {
        String 総菜 = 商品登録.登録する(
                内容(商品区分.総菜, 温度帯.常温), new 単価(new 金額(300))).商品コード().値();

        var 総菜の入荷 = ロットを指定する(入力(総菜, 10, 10, 今日.plusDays(1), null), "LOT-D1");
        assertThatThrownBy(() -> 入荷記録.記録する(総菜の入荷))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("在庫を管理");
    }

    @Test
    void 入荷とロットと履歴は追記だけで_アプリケーションの接続では書き換えられない() {
        String 商品 = 食肉を登録する();
        入荷記録.記録する(ロットを指定する(入力(商品, 10, 10, 今日.plusDays(7), null), "LOT-RO"));

        for (String 表 : new String[] {"入荷データ", "在庫ロット", "入出庫履歴データ"}) {
            assertThatThrownBy(() -> jdbc.update("DELETE FROM \"" + 表 + "\""))
                    .rootCause().hasMessageContaining("permission denied");
        }
    }

    private 入荷の入力 入力(String 商品, int 入荷数量, int 受入数量, LocalDate 期限, String 理由) {
        return new 入荷の入力(
                仕入先(), new 商品コード(商品), 今日, 入荷数量, 受入数量, 期限, 理由, null, "FACTORY-COLD");
    }

    private static 入荷の入力 ロットを指定する(入荷の入力 元, String ロット番号) {
        return new 入荷の入力(
                元.仕入先コード(), 元.商品コード(), 元.入荷日(), 元.入荷数量(), 元.受入数量(), 元.期限(), 元.理由(),
                ロット番号, 元.保管場所コード());
    }

    private String 仕入先() {
        String コード = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '入荷テストの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", コード);
        return コード;
    }

    private String 食肉を登録する() {
        return 商品登録.登録する(内容(商品区分.食肉, 温度帯.冷蔵), new 単価(new 金額(800))).商品コード().値();
    }

    private 商品の内容 内容(商品区分 区分, 温度帯 温度) {
        return new 商品の内容(
                new 商品名("入荷テスト-" + UUID.randomUUID(), "よみ"),
                new 取扱区分(区分, 販売単位.個数売り, 温度),
                new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て));
    }
}
