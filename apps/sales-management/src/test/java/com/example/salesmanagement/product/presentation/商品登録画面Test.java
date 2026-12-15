package com.example.salesmanagement.product.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.product.application.商品の照会;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 商品登録画面Test {

    @Autowired
    private Clock 時計;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の照会 照会;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 画面の選択肢は選べる商品区分を持ち仕様売りは出ない() throws Exception {
        mockMvc.perform(get("/products/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("value=\"常温\" data-categories=\"総菜\"")))
                .andExpect(content().string(Matchers.containsString("value=\"計量売り\" data-categories=\"食肉\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("value=\"仕様売り\""))));
    }

    @Test
    void 食肉を計量売りで規格と原価を付けて登録できる() throws Exception {
        String 名称 = "豚肩ロース" + UUID.randomUUID();

        mockMvc.perform(登録(Map.of("category", "食肉", "name", 名称, "saleUnit", "計量売り",
                        "specification", "ブロック", "standardCost", "180")))
                .andExpect(redirectedUrlPattern("/products/new?registered=PD*"));

        assertThat(jdbc.queryForObject("SELECT \"商品分類コード\" || ' ' || \"規格\" || ' ' || CAST(\"標準原価\" AS INTEGER)"
                        + " FROM \"商品マスタ\" WHERE \"商品名\" = ?", String.class, 名称))
                .isEqualTo("MEAT ブロック 180");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "category|総菜|総菜では冷蔵を選べません",
        "category|x|商品区分を選んでください",
        "category|ギフトセット|ギフトセットは単品として登録できません",
        "saleUnit|x|販売単位を選んでください",
        "temperatureZone|x|温度帯を選んでください",
        "taxType|x|税区分を選んでください",
        "taxType|非課税|非課税",
        "rounding|x|円未満の丸めを選んでください",
        "standardCost|百円|原価は整数で入力してください",
        "retailUnitPrice|99999999999|1,000,000 円以下"
    })
    void 整合しない組み合わせと不正な値は理由を出して登録しない(String 項目, String 値, String 理由) throws Exception {
        String 名称 = "検査品" + UUID.randomUUID();

        mockMvc.perform(登録(Map.of("name", 名称, 項目, 値)))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(理由)));

        assertThat(照会.店頭で販売できる商品を探す(名称, LocalDate.now(時計))).isEmpty();
    }

    @Test
    void 商品と価格の登録が監査ログに残る() throws Exception {
        String 名称 = "監査ハム" + UUID.randomUUID();

        mockMvc.perform(登録(名称, "1200")).andExpect(redirectedUrlPattern("/products/new?registered=PD*"));

        assertThat(jdbc.queryForList("SELECT \"ログインID\" || ' ' || CAST(\"操作\" AS VARCHAR) || ' ' || \"テーブル名\""
                + " FROM \"監査ログデータ\" WHERE \"備考\" = ?", String.class, "商品名: " + 名称 + "、店頭の単価: 1200 円"))
                .containsExactly("senmu 登録 商品マスタ");
    }

    @Test
    void 単価の入力欄は税抜か税込かを示す() throws Exception {
        mockMvc.perform(get("/products/new"))
                .andExpect(content().string(Matchers.containsString("外税は税抜、内税は税込")));
    }

    @Test
    void 登録した商品が保存され商品コードが表示される() throws Exception {
        String 名称 = "ロースハム" + UUID.randomUUID();

        mockMvc.perform(登録(名称, "1200")).andExpect(redirectedUrlPattern("/products/new?registered=PD*"));

        assertThat(照会.店頭で販売できる商品を探す(名称, LocalDate.now(時計))).hasSize(1);
    }

    @Test
    void 商品名が空だと理由を出して入力を残す() throws Exception {
        mockMvc.perform(登録("", "1234"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("商品名を 100 文字以内で入力してください")))
                .andExpect(content().string(Matchers.containsString("value=\"1234\"")));
    }

    @Test
    void 単価が数でないと理由を出して登録しない() throws Exception {
        String 名称 = "ソーセージ" + UUID.randomUUID();

        mockMvc.perform(登録(名称, "千円"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("単価は 1 円以上の整数で入力してください")));

        assertThat(照会.店頭で販売できる商品を探す(名称, LocalDate.now(時計))).isEmpty();
    }

    private static MockHttpServletRequestBuilder 登録(String 名称, String 単価) {
        return 登録(Map.of("name", 名称, "retailUnitPrice", 単価));
    }

    private static MockHttpServletRequestBuilder 登録(Map<String, String> 変える項目) {
        Map<String, String> 項目 = new HashMap<>(Map.of(
                "category", "加工品",
                "name", "ハム",
                "kana", "はむ",
                "saleUnit", "個数売り",
                "temperatureZone", "冷蔵",
                "taxType", "外税",
                "taxRateType", "軽減税率",
                "rounding", "切り捨て",
                "retailUnitPrice", "1200"));
        項目.putAll(変える項目);
        MockHttpServletRequestBuilder 要求 = post("/products").with(csrf());
        項目.forEach(要求::param);
        return 要求;
    }
}
