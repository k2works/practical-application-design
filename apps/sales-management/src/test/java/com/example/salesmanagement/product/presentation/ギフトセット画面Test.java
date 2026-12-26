package com.example.salesmanagement.product.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.util.Objects;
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
class ギフトセット画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 単品の登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 登録の画面は加工品と半調理品だけを構成商品に出す() throws Exception {
        String ハム = 単品(商品区分.加工品, 温度帯.冷蔵);
        String コロッケ = 単品(商品区分.総菜, 温度帯.常温);

        mockMvc.perform(get("/gift-sets/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("name=\"quantity[" + ハム + "]\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("name=\"quantity[" + コロッケ + "]\""))));
    }

    @Test
    void 商品名を渡して開くと_商品名が入った登録の画面になる() throws Exception {
        mockMvc.perform(get("/gift-sets/new").param("name", "歳暮の企画セット"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("name=\"name\" value=\"歳暮の企画セット\"")));
        mockMvc.perform(get("/gift-sets/new"))
                .andExpect(content().string(Matchers.containsString("name=\"name\" value=\"\"")));
    }

    @Test
    void 登録すると一覧に温度帯と構成が出る() throws Exception {
        String ハム = 単品(商品区分.加工品, 温度帯.冷蔵);
        String 漬け = 単品(商品区分.半調理品, 温度帯.冷凍);
        String 名称 = "歳暮セット" + UUID.randomUUID();

        mockMvc.perform(登録(名称).param("quantity[" + ハム + "]", "2").param("quantity[" + 漬け + "]", "1"))
                .andExpect(redirectedUrlPattern("/gift-sets/PD*?registered"));

        mockMvc.perform(get("/gift-sets"))
                .andExpect(content().string(Matchers.containsString(名称)))
                .andExpect(content().string(Matchers.matchesPattern(
                        "(?s).*<td>" + 名称 + "</td>\\s*<td>冷凍</td>.*")))
                .andExpect(content().string(Matchers.containsString(名称の(ハム) + " × 2")))
                .andExpect(content().string(Matchers.containsString(名称の(漬け) + " × 1")));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "''|構成商品を 1 つ以上選んでください",
        "0|数量は 1 以上 999 以下の整数で入力してください",
        "二|数量は 1 以上 999 以下の整数で入力してください"
    })
    void 数量が誤りなら理由を出して入力を残し登録しない(String 数量, String 理由) throws Exception {
        String ハム = 単品(商品区分.加工品, 温度帯.冷蔵);
        String 名称 = "誤りセット" + UUID.randomUUID();

        mockMvc.perform(登録(名称).param("quantity[" + ハム + "]", 数量))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(理由)))
                .andExpect(content().string(Matchers.containsString("value=\"" + 名称 + "\"")));

        assertThat(件数(名称)).isZero();
    }

    @Test
    void 構成にできない区分の商品を指定すると理由を出して登録しない() throws Exception {
        String コロッケ = 単品(商品区分.総菜, 温度帯.常温);
        String 名称 = "総菜セット" + UUID.randomUUID();

        mockMvc.perform(登録(名称).param("quantity[" + コロッケ + "]", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("総菜は構成商品にできません")));

        assertThat(件数(名称)).isZero();
    }

    @Test
    void 詳細は参考原価と版を出し変更すると版が増える() throws Exception {
        String ハム = 単品(商品区分.加工品, 温度帯.冷蔵, 800L);
        String 漬け = 単品(商品区分.半調理品, 温度帯.冷凍, 1500L);
        String ギフト = 登録した(ハム, "2");

        mockMvc.perform(get("/gift-sets/" + ギフト))
                .andExpect(content().string(Matchers.containsString("1,600 円")))
                .andExpect(content().string(Matchers.containsString("name=\"version\" value=\"1\"")));

        mockMvc.perform(変更(ギフト, "1").param("quantity[" + ハム + "]", "2").param("quantity[" + 漬け + "]", "1"))
                .andExpect(redirectedUrlPattern("/gift-sets/PD*?changed"));

        mockMvc.perform(get("/gift-sets/" + ギフト))
                .andExpect(content().string(Matchers.containsString("3,100 円")))
                .andExpect(content().string(Matchers.containsString("版 2")))
                .andExpect(content().string(Matchers.containsString("版 1")))
                .andExpect(content().string(Matchers.containsString("name=\"version\" value=\"2\"")));
    }

    @Test
    void 原価のない商品があると参考原価を出さずに知らせる() throws Exception {
        String ギフト = 登録した(単品(商品区分.加工品, 温度帯.冷蔵), "1");

        mockMvc.perform(get("/gift-sets/" + ギフト))
                .andExpect(content().string(Matchers.containsString("原価が未登録の商品があるため、参考原価は出せません")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("data-cost"))));
    }

    @Test
    void 変更が断られたら理由を出して入力を残す() throws Exception {
        String ハム = 単品(商品区分.加工品, 温度帯.冷蔵);
        String ギフト = 登録した(ハム, "5");

        mockMvc.perform(変更(ギフト, "1").param("quantity[" + ハム + "]", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("構成が変わっていません")))
                .andExpect(content().string(Matchers.matchesPattern(
                        "(?s).*name=\"quantity\\[" + ハム + "\\]\"[^>]*value=\"5\".*")));
    }

    @Test
    void 販売終了した構成商品は新しい版に入らないことを示す() throws Exception {
        String ハム = 単品(商品区分.加工品, 温度帯.冷蔵);
        String ギフト = 登録した(ハム, "1");
        jdbc.update("UPDATE \"商品マスタ\" SET \"販売終了日\" = DATE '2000-01-01' WHERE \"商品コード\" = ?", ハム);

        mockMvc.perform(get("/gift-sets/" + ギフト))
                .andExpect(content().string(Matchers.containsString("販売終了の商品は、新しい版に入りません：" + 名称の(ハム))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("name=\"quantity[" + ハム + "]\""))));
    }

    @Test
    void ギフトセットの商品の画面は温度帯を選べず構成への案内を出す() throws Exception {
        String ギフト = 登録した(単品(商品区分.加工品, 温度帯.冷蔵), "1");

        mockMvc.perform(get("/products/" + ギフト))
                .andExpect(content().string(Matchers.not(Matchers.containsString("value=\"冷凍\""))))
                .andExpect(content().string(Matchers.containsString("href=\"/gift-sets/" + ギフト + "\"")));
    }

    @Test
    void ギフトセットでない商品の詳細は見つからない() throws Exception {
        mockMvc.perform(get("/gift-sets/" + 単品(商品区分.加工品, 温度帯.冷蔵)))
                .andExpect(status().isNotFound());
    }

    private String 登録した(String 構成商品コード, String 数量) throws Exception {
        String 名称 = "詳細セット" + UUID.randomUUID();
        mockMvc.perform(登録(名称).param("quantity[" + 構成商品コード + "]", 数量));
        return jdbc.queryForObject("SELECT \"商品コード\" FROM \"商品マスタ\" WHERE \"商品名\" = ?", String.class, 名称);
    }

    private static MockHttpServletRequestBuilder 変更(String ギフト, String 版) {
        return post("/gift-sets/" + ギフト).with(csrf()).param("version", 版);
    }

    private int 件数(String 名称) {
        return Objects.requireNonNull(
                jdbc.queryForObject("SELECT count(*) FROM \"商品マスタ\" WHERE \"商品名\" = ?", Integer.class, 名称));
    }

    private String 名称の(String 商品コード) {
        return jdbc.queryForObject("SELECT \"商品名\" FROM \"商品マスタ\" WHERE \"商品コード\" = ?", String.class, 商品コード);
    }

    private static MockHttpServletRequestBuilder 登録(String 名称) {
        return post("/gift-sets").with(csrf())
                .param("name", 名称)
                .param("kana", "せっと")
                .param("price", "3000")
                .param("taxType", "外税")
                .param("taxRateType", "軽減税率");
    }

    private String 単品(商品区分 区分, 温度帯 温度) {
        return 単品(区分, 温度, null);
    }

    private String 単品(商品区分 区分, 温度帯 温度, Long 原価) {
        規格と原価 規格 = new 規格と原価(null, 原価 == null ? null : new 金額(原価));
        取扱区分 扱い = new 取扱区分(区分, 販売単位.個数売り, 温度);
        税の扱い 税 = new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て);
        商品名 名称 = new 商品名("中身" + UUID.randomUUID(), "なかみ");
        return 単品の登録.登録する(new 商品の内容(名称, 扱い, 税, 規格), new 単価(new 金額(500))).商品コード().値();
    }
}
