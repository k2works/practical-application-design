package com.example.salesmanagement.sales.application;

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
import com.example.salesmanagement.sales.domain.比べた結果;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.sales.domain.顧客別の購入実績の一覧;
import com.example.salesmanagement.sales.domain.顧客の購入状況;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/**
 * 顧客別の購入状況の照会が、前の期間の紐づけも同じ時点で読む（US-21、Bolt 60-1 の表 9・10）。
 * 前の期間の取り方は、売上の集計と同じ {@link 集計期間#前の期間()}。期間は、テストごとに固有にして母集団を固定する（T53）。
 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 顧客別の購入状況の照会Test {

    @Autowired
    private 顧客別の購入状況の照会 照会;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 日の照会は_前の週の同じ曜日の紐づけと比べる() {
        LocalDate 日 = LocalDate.of(2042, 3, 10);
        String 商品 = 商品を登録する();
        顧客つきで仕込む(商品, 日.minusDays(7), 顧客を登録する());
        匿名で仕込む(商品, 日.minusDays(7));
        顧客つきで仕込む(商品, 日, 顧客を登録する());
        顧客つきで仕込む(商品, 日, 顧客を登録する());

        顧客の購入状況 状況 = 照会.照会する(集計期間.日(日));

        assertThat(状況.紐づけ().件数の率()).contains(new BigDecimal("100.0"));
        assertThat(状況.前期の紐づけ().件数の率()).contains(new BigDecimal("50.0"));
        assertThat(状況.増減().件数の比べた結果()).isEqualTo(new 比べた結果.比べられた(new BigDecimal("50.0")));
    }

    @Test
    void 前の期間にだけ販売があれば_今期の率も増減も出ない() {
        LocalDate 日 = LocalDate.of(2042, 4, 14);
        匿名で仕込む(商品を登録する(), 日.minusDays(7));

        顧客の購入状況 状況 = 照会.照会する(集計期間.日(日));

        assertThat(状況.紐づけ().件数の率()).isEmpty();
        assertThat(状況.増減().比べられるか()).isFalse();
    }

    @Test
    void 上位に入らなかった顧客は_11位以下として同じ時点で読む() {
        LocalDate 日 = LocalDate.of(2042, 5, 12);
        String 商品 = 商品を登録する();
        IntStream.range(0, 顧客別の購入実績の一覧.上位の件数 + 2).forEach(番 -> 顧客つきで仕込む(商品, 日, 顧客を登録する()));

        顧客の購入状況 状況 = 照会.照会する(集計期間.日(日));

        assertThat(状況.上位().人数()).isEqualTo(顧客別の購入実績の一覧.上位の件数);
        assertThat(状況.十一位以下().人数()).isEqualTo(2);
        assertThat(状況.十一位以下().合計金額()).isEqualTo(864L * 2);
    }

    private String 匿名で仕込む(String 商品, LocalDate 日) {
        return 販売の仕込み.仕込む(jdbc, 商品, 日.atTime(10, 0));
    }

    private String 顧客つきで仕込む(String 商品, LocalDate 日, String 顧客) {
        return 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 顧客);
    }

    private String 顧客を登録する() {
        return 顧客登録.登録する(new 顧客名("前期比 " + UUID.randomUUID().toString().substring(0, 8)),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号().値();
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("前期比の商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
