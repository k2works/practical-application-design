package com.example.salesmanagement.sales.datasource;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.sales.domain.顧客紐づけの実績;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/**
 * 顧客紐づけの実績（US-21、Bolt 58-1）の SQL。紐づけの元は、元の販売（店頭販売データ）の顧客。
 * 赤伝は、元伝票番号から元の売上をたどる。期間は、テストごとに固有にして、母集団を固定する（T53）。
 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 売上の顧客紐づけTest {

    @Autowired
    private 売上リポジトリ 売上;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 販売が1件もない期間は_すべて0() {
        assertThat(紐づけ(LocalDate.of(2041, 1, 1), LocalDate.of(2041, 1, 7))).isEqualTo(new 顧客紐づけの実績(0, 0, 0, 0));
    }

    @Test
    void すべて匿名なら_紐づけた分は0() {
        LocalDate 日 = LocalDate.of(2041, 2, 3);
        String 商品 = 商品を登録する();
        匿名で仕込む(商品, 日);
        匿名で仕込む(商品, 日);

        assertThat(紐づけ(日, 日)).isEqualTo(new 顧客紐づけの実績(2, 0, 1728, 0));
    }

    @Test
    void すべて顧客ありなら_全件が紐づく() {
        LocalDate 日 = LocalDate.of(2041, 3, 3);
        String 商品 = 商品を登録する();
        顧客つきで仕込む(商品, 日, 顧客を登録する());

        assertThat(紐づけ(日, 日)).isEqualTo(new 顧客紐づけの実績(1, 1, 864, 864));
    }

    @Test
    void 顧客ありと匿名が1件ずつなら_半分が紐づく() {
        LocalDate 日 = LocalDate.of(2041, 4, 3);
        String 商品 = 商品を登録する();
        顧客つきで仕込む(商品, 日, 顧客を登録する());
        匿名で仕込む(商品, 日);

        assertThat(紐づけ(日, 日)).isEqualTo(new 顧客紐づけの実績(2, 1, 1728, 864));
    }

    @Test
    void 同じ期間の内で販売して取り消すと_件数も金額も紐づけた分も引かれる() {
        LocalDate 日 = LocalDate.of(2041, 5, 3);
        String 商品 = 商品を登録する();
        String 販売 = 顧客つきで仕込む(商品, 日, 顧客を登録する());
        取り消す(販売, 日.plusDays(1));

        assertThat(紐づけ(日, 日.plusDays(1))).isEqualTo(new 顧客紐づけの実績(0, 0, 0, 0));
    }

    @Test
    void 期間の前に販売して期間の内で取り消すと_負になり_率は出ない() {
        LocalDate 販売日 = LocalDate.of(2041, 6, 30);
        LocalDate 取消日 = LocalDate.of(2041, 7, 1);
        String 商品 = 商品を登録する();
        取り消す(顧客つきで仕込む(商品, 販売日, 顧客を登録する()), 取消日);

        顧客紐づけの実績 実績 = 紐づけ(取消日, 取消日);

        assertThat(実績).isEqualTo(new 顧客紐づけの実績(-1, -1, -864, -864));
        assertThat(実績.件数の率()).isEmpty();
    }

    @Test
    void マイグレーションは_空の顧客コードを元の販売と元の売上から埋める() throws Exception {
        LocalDate 販売日 = LocalDate.of(2041, 10, 3);
        String 商品 = 商品を登録する();
        String 販売 = 顧客つきで仕込む(商品, 販売日, 顧客を登録する());
        取り消す(販売, 販売日.plusDays(1));
        匿名で仕込む(商品, 販売日);
        jdbc.update("UPDATE \"売上データ\" SET \"顧客コード\" = NULL, \"顧客枝番\" = NULL WHERE \"売上日\" BETWEEN ? AND ?",
                販売日, 販売日.plusDays(1));
        assertThat(紐づけ(販売日, 販売日.plusDays(1)).紐づけた販売件数()).isZero();

        マイグレーションを流す();

        assertThat(紐づけ(販売日, 販売日)).isEqualTo(new 顧客紐づけの実績(2, 1, 1728, 864));
        assertThat(紐づけ(販売日.plusDays(1), 販売日.plusDays(1))).isEqualTo(new 顧客紐づけの実績(-1, -1, -864, -864));
    }

    @Test
    void 期間の端は含め_前日と翌日は含めない() {
        String 商品 = 商品を登録する();
        匿名で仕込む(商品, LocalDate.of(2041, 7, 31));
        匿名で仕込む(商品, LocalDate.of(2041, 8, 1));
        匿名で仕込む(商品, LocalDate.of(2041, 8, 7));
        匿名で仕込む(商品, LocalDate.of(2041, 8, 8));

        assertThat(紐づけ(LocalDate.of(2041, 8, 1), LocalDate.of(2041, 8, 7)).販売件数()).isEqualTo(2);
    }

    @Test
    void 後入力の販売も数える() {
        LocalDate 日 = LocalDate.of(2041, 9, 3);
        販売の仕込み.仕込む(jdbc, 商品を登録する(), 日.atTime(10, 0), true);

        assertThat(紐づけ(日, 日)).isEqualTo(new 顧客紐づけの実績(1, 0, 864, 0));
    }

    private void マイグレーションを流す() throws Exception {
        String sql = Files.readString(Path.of(
                "src/main/resources/db/migration/V20270702090000__copy_customer_to_sales.sql"));
        Stream.of(sql.split(";\\s*\\R"))
                .filter(文 -> 文.lines().anyMatch(行 -> !行.isBlank() && !行.startsWith("--")))
                .forEach(jdbc::execute);
    }

    private 顧客紐づけの実績 紐づけ(LocalDate 開始, LocalDate 終了) {
        return 売上.直営小売の顧客紐づけ(集計期間.任意(開始, 終了));
    }

    private String 匿名で仕込む(String 商品, LocalDate 日) {
        return 販売の仕込み.仕込む(jdbc, 商品, 日.atTime(10, 0));
    }

    private String 顧客つきで仕込む(String 商品, LocalDate 日, String 顧客) {
        return 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 顧客);
    }

    private void 取り消す(String 販売番号, LocalDate 取消日) {
        long 販売ID = Objects.requireNonNull(jdbc.queryForObject(
                "SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?", Long.class, 販売番号));
        売上.打ち消す(販売ID, 取消日, "EMP-002");
    }

    private String 顧客を登録する() {
        return 顧客登録.登録する(new 顧客名("紐づけ " + UUID.randomUUID().toString().substring(0, 8)),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号().値();
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("紐づけの商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
