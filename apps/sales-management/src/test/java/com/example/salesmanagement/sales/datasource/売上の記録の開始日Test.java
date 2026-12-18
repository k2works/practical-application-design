package com.example.salesmanagement.sales.datasource;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.記録の開始日;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * 直営小売の、売上の記録の開始日（US-21、Bolt 75-1）。開始日は DB 全体の値なので、仕込みはロールバックして残さない。
 * 共有の DB の売上を全部消す例があるので、{@code @Transactional} を外さない。
 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
@Transactional
class 売上の記録の開始日Test {

    private static final LocalDate 早い日 = LocalDate.of(1900, 1, 5);

    @Autowired
    private 売上リポジトリ 売上;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 直営小売の売上が1件もなければ_開始日はない() {
        jdbc.update("DELETE FROM \"売上明細\"");
        jdbc.update("DELETE FROM \"売上データ\"");

        assertThat(売上.直営小売の記録の開始日()).isEmpty();
    }

    @Test
    void 匿名の販売も含めて_最も早い売上日() {
        String 顧客の販売 = 仕込む(早い日.plusDays(1));
        jdbc.update("UPDATE \"売上データ\" SET \"顧客コード\" = (SELECT MIN(\"取引先コード\") FROM \"顧客マスタ\"), \"顧客枝番\" = '00'"
                + " WHERE \"売上番号\" = ?", "S-" + 顧客の販売.substring(3));
        仕込む(早い日);

        assertThat(売上.直営小売の記録の開始日()).contains(new 記録の開始日(早い日));
    }

    @Test
    void 卸売の売上は_より早くても使わない() {
        String 卸売 = 仕込む(早い日.minusDays(1));
        販売の仕込み.卸売にする(jdbc, 卸売);
        仕込む(早い日);

        assertThat(売上.直営小売の記録の開始日()).contains(new 記録の開始日(早い日));
    }

    @Test
    void 最も早い販売を取り消しても_開始日はその日のまま() {
        String 販売 = 仕込む(早い日);
        long 販売ID = Objects.requireNonNull(jdbc.queryForObject(
                "SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?", Long.class, 販売));
        売上.打ち消す(販売ID, 早い日.plusDays(1), "EMP-002");

        assertThat(売上.直営小売の記録の開始日()).contains(new 記録の開始日(早い日));
    }

    private String 仕込む(LocalDate 日) {
        return 販売の仕込み.仕込む(jdbc, 商品を登録する(), 日.atTime(10, 0));
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("開始日の商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
