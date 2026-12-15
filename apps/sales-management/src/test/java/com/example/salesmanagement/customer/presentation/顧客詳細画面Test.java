package com.example.salesmanagement.customer.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** 顧客の詳細（S-04）。基本情報と直近 10 件の購買履歴を出し、閲覧を監査に残す（US-09）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class 顧客詳細画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 顧客の登録 登録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 履歴のない顧客は初回と示す() throws Exception {
        String 番号 = 顧客を登録する("初回 花子");

        mockMvc.perform(get("/customers/" + 番号))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("初回 花子")))
                .andExpect(content().string(Matchers.containsString("初回")))
                .andExpect(content().string(Matchers.containsString("提案の記録はまだありません")));
    }

    @Test
    void 電話番号は一部を伏せて示す() throws Exception {
        String 電話 = "090" + String.format("%08d", Math.abs(UUID.randomUUID().getLeastSignificantBits()) % 100_000_000L);
        String 番号 = 登録.登録する(new 顧客名("伏せる 太郎"), new 顧客識別(new 電話番号(電話), null)).顧客番号().値();

        mockMvc.perform(get("/customers/" + 番号))
                .andExpect(content().string(Matchers.containsString("090-****-" + 電話.substring(7))))
                .andExpect(content().string(Matchers.not(Matchers.containsString(電話))));
    }

    @Test
    void 購買履歴を新しい順に最大10件示す() throws Exception {
        String 番号 = 顧客を登録する("履歴 次郎");
        String 商品コード = 商品を登録する();
        for (int i = 1; i <= 12; i++) {
            販売を記録する(番号, 商品コード, i);
        }

        String 画面 = mockMvc.perform(get("/customers/" + 番号)).andReturn().getResponse().getContentAsString();

        assertThat(画面).doesNotContain("初回");
        assertThat(画面.split("履歴の商品").length - 1).isEqualTo(10);
        assertThat(画面.indexOf("12 g")).isLessThan(画面.indexOf("3 g"));
        assertThat(画面).doesNotContain(">2 g<").doesNotContain(">1 g<");
    }

    @Test
    void 閲覧を監査に残し備考に個人情報を書かない() throws Exception {
        String 番号 = 顧客を登録する("監査 三郎");

        mockMvc.perform(get("/customers/" + 番号)).andExpect(status().isOk());

        String 備考 = jdbc.queryForObject(
                "SELECT COALESCE(\"備考\", '') FROM \"監査ログデータ\" WHERE \"レコードID\" = ?"
                        + " AND CAST(\"操作\" AS VARCHAR) = '閲覧' ORDER BY \"ID\" DESC LIMIT 1",
                String.class, 番号);
        assertThat(備考).isNotEmpty().doesNotContain("監査 三郎");
    }

    @Test
    void いない顧客は404() throws Exception {
        mockMvc.perform(get("/customers/CST999999")).andExpect(status().isNotFound());
    }

    private String 顧客を登録する(String 氏名) {
        return 登録.登録する(new 顧客名(氏名), new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8))))
                .顧客番号().値();
    }

    private String 商品を登録する() {
        商品 商品 = 商品登録.登録する(
                new 商品の内容(
                        new 商品名("履歴のテスト商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.計量売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(1200)));
        return 商品.商品コード().値();
    }

    /** 販売の確定の代わりに、記録を直接入れる。重量 g で、日時を i 分ずつ進める。 */
    private void 販売を記録する(String 顧客番号, String 商品コード, int g) {
        String 販売番号 = "TH" + UUID.randomUUID().toString().substring(0, 12);
        jdbc.update("INSERT INTO \"店頭販売データ\" (\"店頭販売番号\", \"販売日\", \"販売日時\", \"担当者コード\", \"顧客コード\","
                + " \"顧客枝番\", \"販売金額\", \"消費税額\", \"販売合計\", \"確定要求ID\", \"作成者\", \"更新者\")"
                + " VALUES (?, CURRENT_DATE, TIMESTAMPADD(MINUTE, ?, CURRENT_TIMESTAMP),"
                + " (SELECT MIN(\"社員コード\") FROM \"社員マスタ\"), ?, '00', 100, 8, 108, ?, 't', 't')",
                販売番号, g, 顧客番号, UUID.randomUUID());
        jdbc.update("INSERT INTO \"店頭販売明細\" (\"店頭販売ID\", \"行番号\", \"商品コード\", \"商品名\", \"販売単位\", \"数量\","
                + " \"単位\", \"単価\", \"金額\", \"税区分\", \"消費税率\", \"消費税額\", \"作成者\", \"更新者\")"
                + " VALUES ((SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?), 1, ?, '履歴の商品',"
                + " CAST('計量売り' AS \"販売単位\"), ?, 'g', 100, 100, CAST('外税' AS \"税区分\"), 8, 8, 't', 't')",
                販売番号, 商品コード, g);
    }
}
