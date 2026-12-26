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
import com.example.salesmanagement.shared.EC売上の行;
import com.example.salesmanagement.shared.EC売上の行の一覧;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.売上の計上の窓口;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の記録;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 本番と同じ PostgreSQL で、64 文字の EC 注文番号で、在庫の引当と売上の計上ができることを確かめる（Bolt 111-2b。
 * 列を 64 文字に広げた承認 2026-12-27）。窓口は本物を使う。売上は EC の販路・種別「出荷」で入り、顧客番号は空（G5）。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresEcLongOrderNumberTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final int 最長の注文番号 = 64;

    @Autowired
    private 在庫の引当の窓口 在庫;

    @Autowired
    private 売上の計上の窓口 売上;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PlatformTransactionManager 取引管理;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("eclongorder");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    private static String 長い注文番号() {
        return ("EC-" + UUID.randomUUID() + UUID.randomUUID()).substring(0, 最長の注文番号);
    }

    private 商品コード 入荷した商品() {
        商品コード 商品 = 商品登録.登録する(
                new 商品の内容(
                        new 商品名("長い注文番号のテスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.内税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(1080))).商品コード();
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '長い注文番号のテストの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", 仕入先);
        入荷記録.記録する(new 入荷の入力(
                仕入先, 商品, 今日, 5, 5, 今日.plusDays(10), null, "LOT-" + UUID.randomUUID().toString().substring(0, 8),
                "FACTORY-COLD"));
        return 商品;
    }

    @Test
    void 注文番号が64文字でも_在庫を引き当てられる() {
        商品コード 商品 = 入荷した商品();
        String 注文番号 = 長い注文番号();

        var 引当 = new TransactionTemplate(取引管理).execute(状態 -> 在庫.引き当てる(商品, 1, 注文番号));

        assertThat(引当.番号の並び().toList()).hasSize(1);
        assertThat(jdbc.queryForObject("SELECT \"呼び出し元の番号\" FROM \"引当データ\" WHERE \"引当番号\" = ?", String.class,
                引当.番号の並び().findFirst().orElseThrow())).isEqualTo(注文番号).hasSize(最長の注文番号);
    }

    @Test
    void 注文番号が64文字でも_売上をECの販路で計上でき_顧客番号は空() {
        商品コード 商品 = 入荷した商品();
        String 注文番号 = 長い注文番号();

        new TransactionTemplate(取引管理).executeWithoutResult(状態 -> 売上.出荷から計上する(
                注文番号, 今日, new EC売上の行の一覧(List.of(new EC売上の行(商品, 2, new 金額(2160))))));

        var 行 = jdbc.queryForMap("SELECT \"販路\"::text AS 販路, \"発生元の伝票種別\"::text AS 種別, \"顧客コード\" AS 顧客,"
                + " \"消費税額\" AS 税, \"売上合計\" AS 合計 FROM \"売上データ\" WHERE \"発生元の伝票番号\" = ?", 注文番号);
        assertThat(行).containsEntry("販路", "EC").containsEntry("種別", "出荷").containsEntry("顧客", null);
        assertThat(((Number) 行.get("税")).longValue()).isEqualTo(160);
        assertThat(((Number) 行.get("合計")).longValue()).isEqualTo(2160);
    }
}
