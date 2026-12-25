package com.example.salesmanagement.productplan.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.発生元の伝票;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.取扱の指定;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.課税の指定;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** 商品登録済の企画は、その商品の最初の売上で「販売中」になる（US-28）。状態は売上から導き、書き込まない。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 企画の販売中Test {

    private static final LocalDateTime 朝 = LocalDateTime.of(2030, 4, 1, 9, 0);

    @Autowired
    private 商品企画の記録 記録;

    @Autowired
    private 商品企画の照会 照会;

    @Autowired
    private 企画の商品登録 商品登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private 売上リポジトリ 売上;

    @Test
    void 売上が無ければ_商品登録済のまま_販売開始日もない() {
        String 番号 = 商品にした企画();

        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.商品登録済);
        assertThat(照会.販売開始日(番号)).isEmpty();
    }

    @Test
    void 売上があれば_販売中になり_最初の売上日が販売開始日() {
        String 番号 = 商品にした企画();
        String 商品 = 照会.商品(番号).orElseThrow().値();
        販売の仕込み.仕込む(jdbc, 商品, 朝.plusDays(3));
        販売の仕込み.仕込む(jdbc, 商品, 朝);

        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.販売中);
        assertThat(照会.販売開始日(番号)).contains(LocalDate.of(2030, 4, 1));
        assertThat(照会.一覧().企画()).anySatisfy(企画 -> {
            assertThat(企画.番号().値()).isEqualTo(番号);
            assertThat(企画.状態()).isEqualTo(企画の状態.販売中);
        });
    }

    @Test
    void 売った後に赤伝で取り消しても_販売中のまま_販売開始日も変わらない() {
        String 番号 = 商品にした企画();
        String 商品 = 照会.商品(番号).orElseThrow().値();
        String 販売 = 販売の仕込み.仕込む(jdbc, 商品, 朝);
        売上.打ち消す(発生元の伝票.店頭販売(販売), 朝.toLocalDate().plusDays(1), "EMP-002");

        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.販売中);
        assertThat(照会.販売開始日(番号)).contains(LocalDate.of(2030, 4, 1));
    }

    @Test
    void 他の商品の売上は_数えない() {
        String 番号 = 商品にした企画();
        商品コード 別の商品 = 別の商品();
        販売の仕込み.仕込む(jdbc, 別の商品.値(), 朝);

        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.商品登録済);
    }

    @Test
    void 採用までの企画は_商品が無いので_販売開始日もない() {
        String 番号 = 記録.起こす("採用の企画-" + UUID.randomUUID(), "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "試作", 300);
        記録.採用する(番号, "原価が収まる");

        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.採用);
        assertThat(照会.販売開始日(番号)).isEmpty();
    }

    private String 商品にした企画() {
        String 番号 = 記録.起こす("販売中の企画-" + UUID.randomUUID(), "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "試作", 320);
        記録.採用する(番号, "原価が収まる");
        商品登録.登録する(番号, new 取扱の指定("加工品", 販売単位.個数売り, "冷蔵"),
                new 課税の指定(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て), new 金額(800));
        return 番号;
    }

    private 商品コード 別の商品() {
        String 番号 = 商品にした企画();
        return 照会.商品(番号).orElseThrow();
    }
}
