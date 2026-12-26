package com.example.salesmanagement.productplan.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.productplan.domain.期間の指定;
import com.example.salesmanagement.productplan.domain.週ごとの販売;
import com.example.salesmanagement.productplan.domain.販売反応;
import com.example.salesmanagement.productplan.domain.販路ごとの販売;
import com.example.salesmanagement.proposal.application.提案の依頼;
import com.example.salesmanagement.proposal.application.提案の記録;
import com.example.salesmanagement.proposal.application.提案への反応の追記;
import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.反応の記録;
import com.example.salesmanagement.proposal.domain.提案の内容;
import com.example.salesmanagement.proposal.domain.提案商品の一覧;
import com.example.salesmanagement.proposal.domain.提案番号;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.発生元の伝票;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.取扱の指定;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.課税の指定;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.顧客番号;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** 企画した商品の販売反応（US-29）。売上と提案から導き、書き込まない。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("staff")
class 販売反応の照会Test {

    private static final LocalDateTime 最初の週 = LocalDateTime.of(2030, 3, 18, 9, 0);

    @Autowired
    private 商品企画の記録 記録;

    @Autowired
    private 企画の商品登録 商品登録;

    @Autowired
    private 販売反応の照会 照会;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 提案の記録 提案記録;

    @Autowired
    private 提案への反応の追記 反応追記;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private 売上リポジトリ 売上;

    @Autowired
    private 商品企画の照会 商品の照会;

    @Test
    void 商品にしていない企画は_販売反応がない() {
        String 番号 = 記録.起こす("未登録の企画-" + UUID.randomUUID(), "狙い", "店頭").番号().値();

        assertThat(照会.照会(番号)).isEmpty();
    }

    @Test
    void 売れていなければ_数字は空で_反応も0件() {
        String 番号 = 商品にした企画();

        販売反応 結果 = 照会.照会(番号).orElseThrow();

        assertThat(結果.売れている()).isFalse();
        assertThat(結果.販路別().空()).isTrue();
        assertThat(結果.週次().空()).isTrue();
        assertThat(結果.反応().合計()).isZero();
    }

    @Test
    void 販路別と週次の合計は一致し_他の商品の売上は数えない() {
        String 番号 = 商品にした企画();
        商品コード 商品 = 照会に使う商品(番号);
        販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週);
        販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週.plusDays(2));
        String 卸売の販売 = 販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週.plusDays(14));
        販売の仕込み.卸売にする(jdbc, 卸売の販売);
        販売の仕込み.仕込む(jdbc, 他の商品(), 最初の週);

        販売反応 結果 = 照会.照会(番号).orElseThrow();

        assertThat(結果.売れている()).isTrue();
        assertThat(結果.開始()).isEqualTo(LocalDate.of(2030, 3, 18));
        assertThat(結果.週次()).extracting(週ごとの販売::週の月曜)
                .containsExactly(LocalDate.of(2030, 3, 18), LocalDate.of(2030, 3, 25), LocalDate.of(2030, 4, 1));
        assertThat(結果.週次()).extracting(週ごとの販売::数量)
                .usingComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .containsExactly(new BigDecimal("2"), BigDecimal.ZERO, BigDecimal.ONE);
        assertThat(結果.販路別()).extracting(販路ごとの販売::販路)
                .containsExactlyInAnyOrder(販路.直営小売, 販路.卸売);
        long 販路の合計 = 結果.販路別().合計金額();
        long 週の合計 = 結果.週次().合計金額();
        assertThat(販路の合計).isPositive().isEqualTo(週の合計).isEqualTo(結果.合計金額());
        assertThat(結果.合計数量()).isEqualByComparingTo("3");
    }

    @Test
    void 赤伝は引かれ_別の週の赤伝は_その週を負にし_同じ日の全額の取消は_行が消える() {
        String 番号 = 商品にした企画();
        商品コード 商品 = 照会に使う商品(番号);
        販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週);
        String 取り消す販売 = 販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週.plusDays(1));
        String 翌週に取り消す販売 = 販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週.plusDays(2));
        売上.打ち消す(発生元の伝票.店頭販売(取り消す販売), 最初の週.toLocalDate().plusDays(1), "EMP-002");
        売上.打ち消す(発生元の伝票.店頭販売(翌週に取り消す販売), 最初の週.toLocalDate().plusDays(8), "EMP-002");

        販売反応 結果 = 照会.照会(番号).orElseThrow();

        assertThat(結果.週次()).extracting(週ごとの販売::週の月曜)
                .containsExactly(LocalDate.of(2030, 3, 18), LocalDate.of(2030, 3, 25), LocalDate.of(2030, 4, 1));
        assertThat(結果.週次()).extracting(週ごとの販売::数量)
                .usingComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .containsExactly(new BigDecimal("2"), new BigDecimal("-1"), BigDecimal.ZERO);
        assertThat(結果.合計数量()).isEqualByComparingTo("1");
        assertThat(結果.販路別().合計金額()).isEqualTo(結果.週次().合計金額()).isEqualTo(結果.合計金額());
    }

    @Test
    void 期間を指定すると_その期間の売上だけを数え_週は期間の週から並ぶ() {
        String 番号 = 商品にした企画();
        商品コード 商品 = 照会に使う商品(番号);
        販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週);
        販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週.plusDays(2));
        販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週.plusDays(14));

        販売反応 結果 = 照会.照会(番号, new 期間の指定(LocalDate.of(2030, 3, 19), LocalDate.of(2030, 3, 31))).orElseThrow();

        assertThat(結果.開始()).isEqualTo(LocalDate.of(2030, 3, 19));
        assertThat(結果.終了()).isEqualTo(LocalDate.of(2030, 3, 31));
        assertThat(結果.合計数量()).isEqualByComparingTo("1");
        assertThat(結果.週次()).extracting(週ごとの販売::週の月曜)
                .containsExactly(LocalDate.of(2030, 3, 18), LocalDate.of(2030, 3, 25));
    }

    @Test
    void 開始だけの指定は今日までを数え_売れていない期間は_数字が空になる() {
        String 番号 = 商品にした企画();
        商品コード 商品 = 照会に使う商品(番号);
        販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週);
        販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週.plusDays(14));

        assertThat(照会.照会(番号, new 期間の指定(LocalDate.of(2030, 3, 19), null)).orElseThrow().合計数量())
                .isEqualByComparingTo("1");
        販売反応 売れていない期間 = 照会.照会(番号, new 期間の指定(LocalDate.of(2030, 3, 1), LocalDate.of(2030, 3, 10)))
                .orElseThrow();
        assertThat(売れていない期間.売れている()).isFalse();
        assertThat(売れていない期間.開始()).isEqualTo(LocalDate.of(2030, 3, 1));
    }

    @Test
    void 期間の指定の誤りは_断る_売れていない商品でも同じ() {
        String 番号 = 商品にした企画();

        期間の指定 逆順 = new 期間の指定(LocalDate.of(2030, 4, 1), LocalDate.of(2030, 3, 1));
        assertThatThrownBy(() -> 照会.照会(番号, 逆順))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("期間の開始は、終了の日以前");
    }

    @Test
    void 提案の反応は_現在の反応だけを数え_他の商品の提案は数えない() {
        String 番号 = 商品にした企画();
        商品コード 商品 = 照会に使う商品(番号);
        顧客番号 顧客 = 顧客を登録する();
        提案番号 変わった提案 = 提案する(顧客, 商品, 反応.喜んだ);
        反応追記.追記する(変わった提案, new 反応の記録(反応.合わなかった, null), UUID.randomUUID());
        提案する(顧客, 商品, 反応.喜んだ);
        提案する(顧客, 商品, 反応.未確認);
        販売の仕込み.仕込む(jdbc, 商品.値(), 最初の週);
        提案する(顧客, new 商品コード(他の商品()), 反応.喜んだ);

        var 内訳 = 照会.照会(番号).orElseThrow().反応();

        assertThat(内訳.喜んだ()).isEqualTo(1);
        assertThat(内訳.合わなかった()).isEqualTo(1);
        assertThat(内訳.未確認()).isEqualTo(1);
        assertThat(内訳.ふつう()).isZero();
        assertThat(内訳.合計()).isEqualTo(3);
    }

    private 提案番号 提案する(顧客番号 顧客, 商品コード 商品, 反応 最初の反応) {
        return 提案記録.記録する(new 提案の依頼(UUID.randomUUID(), 顧客,
                new 提案の内容(new 提案商品の一覧(List.of(商品)), null, null), new 反応の記録(最初の反応, null)));
    }

    private 顧客番号 顧客を登録する() {
        return 顧客登録.登録する(new 顧客名("反応 確認"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号();
    }

    private 商品コード 照会に使う商品(String 番号) {
        return 商品の照会.商品(番号).orElseThrow();
    }

    private String 他の商品() {
        return 商品の照会.商品(商品にした企画()).orElseThrow().値();
    }

    private String 商品にした企画() {
        String 番号 = 記録.起こす("反応の企画-" + UUID.randomUUID(), "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "試作", 320);
        記録.採用する(番号, "原価が収まる");
        商品登録.登録する(番号, new 取扱の指定("加工品", 販売単位.個数売り, "冷蔵"),
                new 課税の指定(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て), new 金額(800));
        return 番号;
    }
}
