package com.example.salesmanagement.retail.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.util.Objects;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class 店頭販売APITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 登録;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String 商品コード;

    @BeforeEach
    void 商品を用意する() {
        商品コード = 登録.登録する(
                        new 商品の内容(
                                new 商品名("評価用ハム", "はむ"),
                                new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                                new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                        new 単価(new 金額(1200)))
                .商品コード()
                .値();
    }

    @Test
    void 下書きを評価すると金額と合計が返る() throws Exception {
        mockMvc.perform(評価("[{\"productCode\":\"" + 商品コード + "\",\"quantity\":2}]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[0].name").value("評価用ハム"))
                .andExpect(jsonPath("$.lines[0].unitPrice").value(1200))
                .andExpect(jsonPath("$.lines[0].amount").value(2400))
                .andExpect(jsonPath("$.subtotal").value(2400))
                .andExpect(jsonPath("$.tax").value(192))
                .andExpect(jsonPath("$.totalIncludingTax").value(2592))
                .andExpect(jsonPath("$.confirmable").value(true))
                .andExpect(jsonPath("$.reasons.length()").value(0));
    }

    @Test
    void 下書きの評価は何も記録しない() throws Exception {
        String 件数 = "SELECT (SELECT count(*) FROM \"店頭販売データ\") + (SELECT count(*) FROM \"売上データ\")";
        Integer 評価の前 = jdbcTemplate.queryForObject(件数, Integer.class);

        mockMvc.perform(評価("[{\"productCode\":\"" + 商品コード + "\",\"quantity\":2}]"))
                .andExpect(status().isOk());

        assertThat(jdbcTemplate.queryForObject(件数, Integer.class)).isEqualTo(評価の前);
    }

    @Test
    void 明細が無いと確定できない理由を返す() throws Exception {
        mockMvc.perform(評価("[]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.confirmable").value(false))
                .andExpect(jsonPath("$.reasons[0]").value("商品を加えてください"));
    }

    @Test
    void 販売できない商品は明細から外して理由を返す() throws Exception {
        mockMvc.perform(評価("[{\"productCode\":\"PD999999\",\"quantity\":1}]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(0))
                .andExpect(jsonPath("$.confirmable").value(false))
                .andExpect(jsonPath("$.reasons[0]").value("商品コード PD999999 は販売できません"));
    }

    @Test
    void 個数が0は422() throws Exception {
        mockMvc.perform(評価("[{\"productCode\":\"" + 商品コード + "\",\"quantity\":0}]"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code").value("BUSINESS_RULE_VIOLATION"))
                .andExpect(jsonPath("$.detail").value("個数は 1 以上で入力してください"));
    }

    @Test
    void 確定すると番号が付き販売と売上が記録される() throws Exception {
        String 確定要求ID = UUID.randomUUID().toString();

        mockMvc.perform(確定(確定要求ID, "[{\"productCode\":\"" + 商品コード + "\",\"quantity\":2}]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saleNumber").value(Matchers.matchesPattern("TS-\\d{8}-\\d{4}")))
                .andExpect(jsonPath("$.totalIncludingTax").value(2592));

        assertThat(jdbcTemplate.queryForMap(
                        "SELECT s.\"売上番号\" AS no, CAST(s.\"販路\" AS VARCHAR) AS route, s.\"売上合計\" AS total,"
                                + " s.\"担当者コード\" AS staff, d.\"商品コード\" AS product, d.\"金額\" AS amount"
                                + " FROM \"店頭販売データ\" r"
                                + " JOIN \"売上データ\" s ON s.\"発生元の伝票番号\" = r.\"店頭販売番号\""
                                + " JOIN \"売上明細\" d ON d.\"売上ID\" = s.\"ID\""
                                + " WHERE r.\"確定要求ID\" = CAST(? AS UUID)",
                        確定要求ID))
                .satisfies(行 -> {
                    assertThat(行.get("no").toString()).matches("SL-\\d{6}-\\d{5}");
                    assertThat(行).containsEntry("route", "直営小売");
                    assertThat(行.get("total").toString()).startsWith("2592");
                    assertThat(行).containsEntry("staff", "EMP-002").containsEntry("product", 商品コード);
                    assertThat(行.get("amount").toString()).startsWith("2400");
                });
    }

    @Test
    void 番号は続きになる() throws Exception {
        String 一件目 = 確定した番号();
        String 二件目 = 確定した番号();

        assertThat(Integer.parseInt(二件目.substring(二件目.length() - 4)))
                .isEqualTo(Integer.parseInt(一件目.substring(一件目.length() - 4)) + 1);
    }

    @Test
    void 販売できない商品があると確定せず何も記録しない() throws Exception {
        int 記録の前 = 販売の件数();

        mockMvc.perform(確定(UUID.randomUUID().toString(), "[{\"productCode\":\"PD999999\",\"quantity\":1}]"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail").value("商品コード PD999999 は販売できません"));

        assertThat(販売の件数()).isEqualTo(記録の前);
    }

    @Test
    void 同じ確定要求IDの再送は同じ応答を返して1件だけ記録する() throws Exception {
        String 確定要求ID = UUID.randomUUID().toString();
        String 明細 = "[{\"productCode\":\"" + 商品コード + "\",\"quantity\":2}]";
        String 最初 = mockMvc.perform(確定(確定要求ID, 明細))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        int 記録の後 = 販売の件数();

        mockMvc.perform(確定(確定要求ID, 明細))
                .andExpect(status().isCreated())
                .andExpect(content().json(最初, JsonCompareMode.STRICT));

        assertThat(販売の件数()).isEqualTo(記録の後);
    }

    @Test
    void 同じ確定要求IDで内容が違えば409と記録済みの販売番号を返す() throws Exception {
        String 確定要求ID = UUID.randomUUID().toString();
        String 番号 = JsonMapper.shared()
                .readTree(mockMvc.perform(
                                確定(確定要求ID, "[{\"productCode\":\"" + 商品コード + "\",\"quantity\":2}]"))
                        .andReturn()
                        .getResponse()
                        .getContentAsString())
                .path("saleNumber")
                .asString();
        int 記録の後 = 販売の件数();

        mockMvc.perform(確定(確定要求ID, "[{\"productCode\":\"" + 商品コード + "\",\"quantity\":3}]"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("REQUEST_CONTENT_MISMATCH"))
                .andExpect(jsonPath("$.saleNumber").value(番号))
                .andExpect(jsonPath("$.detail").value(Matchers.containsString(番号)));

        assertThat(販売の件数()).isEqualTo(記録の後);
    }

    @Test
    void 内税の商品を含む2明細の税区分と消費税額を売上に記録する() throws Exception {
        String 内税の商品 = 登録.登録する(
                        new 商品の内容(
                                new 商品名("内税のベーコン", "べーこん"),
                                new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                                new 税の扱い(税区分.内税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                        new 単価(new 金額(1000)))
                .商品コード()
                .値();
        String 確定要求ID = UUID.randomUUID().toString();

        mockMvc.perform(確定(確定要求ID, "[{\"productCode\":\"" + 商品コード + "\",\"quantity\":2},"
                        + "{\"productCode\":\"" + 内税の商品 + "\",\"quantity\":1}]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalIncludingTax").value(3592));

        assertThat(jdbcTemplate.queryForList(
                        "SELECT CAST(d.\"税区分\" AS VARCHAR) || ':' || CAST(d.\"消費税額\" AS INTEGER)"
                                + " FROM \"店頭販売データ\" r"
                                + " JOIN \"売上データ\" s ON s.\"発生元の伝票番号\" = r.\"店頭販売番号\""
                                + " JOIN \"売上明細\" d ON d.\"売上ID\" = s.\"ID\""
                                + " WHERE r.\"確定要求ID\" = CAST(? AS UUID) ORDER BY d.\"行番号\"",
                        String.class,
                        確定要求ID))
                .containsExactly("外税:192", "内税:74");
    }

    @Test
    void 計量売りの253gを確定すると本体2274円で重量とg単位が記録される() throws Exception {
        String 計量の商品 = 登録.登録する(
                        new 商品の内容(
                                new 商品名("API の豚ロース", "ぶたろーす"),
                                new 取扱区分(商品区分.食肉, 販売単位.計量売り, 温度帯.冷蔵),
                                new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                        new 単価(new 金額(899)))
                .商品コード()
                .値();
        String 確定要求ID = UUID.randomUUID().toString();

        mockMvc.perform(評価("[{\"productCode\":\"" + 計量の商品 + "\",\"quantity\":253}]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[0].saleUnit").value("計量売り"))
                .andExpect(jsonPath("$.lines[0].amount").value(2274))
                .andExpect(jsonPath("$.confirmable").value(true));
        mockMvc.perform(確定(確定要求ID, "[{\"productCode\":\"" + 計量の商品 + "\",\"quantity\":253}]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(2274))
                .andExpect(jsonPath("$.tax").value(181))
                .andExpect(jsonPath("$.totalIncludingTax").value(2455));

        assertThat(jdbcTemplate.queryForList(
                        "SELECT CAST(d.\"数量\" AS INTEGER) || d.\"単位\" FROM \"店頭販売明細\" d"
                                + " JOIN \"店頭販売データ\" r ON r.\"ID\" = d.\"店頭販売ID\""
                                + " WHERE r.\"確定要求ID\" = CAST(? AS UUID)",
                        String.class,
                        確定要求ID))
                .containsExactly("253g");
    }

    @Test
    void 数量が上限を超えると422() throws Exception {
        mockMvc.perform(評価("[{\"productCode\":\"" + 商品コード + "\",\"quantity\":100000}]"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail").value("数量は 99999 までです"));
    }

    private String 確定した番号() throws Exception {
        String 応答 = mockMvc.perform(
                        確定(UUID.randomUUID().toString(), "[{\"productCode\":\"" + 商品コード + "\",\"quantity\":1}]"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonMapper.shared().readTree(応答).path("saleNumber").asString();
    }

    private static MockHttpServletRequestBuilder 確定(String 確定要求ID, String 明細) {
        return post("/api/v1/retail-sales")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"requestId\":\"" + 確定要求ID + "\",\"lines\":" + 明細 + "}");
    }

    private int 販売の件数() {
        return Objects.requireNonNull(
                jdbcTemplate.queryForObject("SELECT count(*) FROM \"店頭販売データ\"", Integer.class));
    }

    private static MockHttpServletRequestBuilder 評価(String 明細) {
        return post("/api/v1/retail-sales/preview")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"lines\":" + 明細 + "}");
    }
}
