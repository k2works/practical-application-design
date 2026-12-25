package com.example.salesmanagement.productplan.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.productplan.domain.企画の判断;
import com.example.salesmanagement.productplan.domain.判断の区分;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.取扱の指定;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.課税の指定;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** 商品にした企画の、継続・改良・終了の判断を、理由つきで追記する（US-29）。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 企画の判断の記録Test {

    @Autowired
    private 商品企画の記録 企画記録;

    @Autowired
    private 企画の商品登録 商品登録;

    @Autowired
    private 企画の判断の記録 判断記録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 判断は_追記され_履歴に新しい順で残る() {
        String 番号 = 商品にした企画();

        判断記録.記録する(番号, "改良", "衣が厚いという声が多い");
        判断記録.記録する(番号, "継続", "改良して、反応が戻った");

        var 履歴 = 判断記録.履歴(番号);
        assertThat(履歴.件数()).isEqualTo(2);
        assertThat(履歴.stream().map(企画の判断::区分)).containsExactly(判断の区分.継続, 判断の区分.改良);
        assertThat(履歴.stream().map(企画の判断::理由)).containsExactly("改良して、反応が戻った", "衣が厚いという声が多い");
    }

    @Test
    void 商品にしていない企画の判断は_断る() {
        String 番号 = 企画記録.起こす("判断の企画-" + UUID.randomUUID(), "狙い", "店頭").番号().値();

        assertThatThrownBy(() -> 判断記録.記録する(番号, "継続", "理由"))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("判断を残せるのは、商品にした企画だけです");
    }

    @Test
    void 区分と理由が正しくなければ_断る() {
        String 番号 = 商品にした企画();
        String 長い理由 = "あ".repeat(201);

        assertThatThrownBy(() -> 判断記録.記録する(番号, "保留", "理由"))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("判断は、継続・改良・終了から選んでください");
        assertThatThrownBy(() -> 判断記録.記録する(番号, "継続", " "))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("理由を入力してください");
        assertThatThrownBy(() -> 判断記録.記録する(番号, "継続", 長い理由))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("理由は 200 文字以内で入力してください");
        assertThat(判断記録.履歴(番号).件数()).isZero();
    }

    @Test
    void 判断は_企画の状態を変えない() {
        String 番号 = 商品にした企画();

        判断記録.記録する(番号, "終了", "売れ行きが続かない");

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM \"企画状態履歴データ\" h JOIN \"商品企画データ\" p"
                + " ON p.\"ID\" = h.\"企画ID\" WHERE p.\"企画番号\" = ? AND h.\"状態\" = '商品登録済'", Integer.class, 番号))
                .isEqualTo(1);
    }

    private String 商品にした企画() {
        String 番号 = 企画記録.起こす("判断の企画-" + UUID.randomUUID(), "狙い", "店頭").番号().値();
        企画記録.試作を記録する(番号, "試作", 320);
        企画記録.採用する(番号, "原価が収まる");
        商品登録.登録する(番号, new 取扱の指定("加工品", 販売単位.個数売り, "冷蔵"),
                new 課税の指定(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て), new 金額(800));
        return 番号;
    }
}
