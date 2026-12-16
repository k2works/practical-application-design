package com.example.salesmanagement.retail.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.購買履歴の照会;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.shared.顧客番号;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** 販売の確定に、顧客（任意）と支払手段（任意）を持たせる（US-13、US-11）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class 店頭販売の顧客紐づけAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 購買履歴の照会 履歴;

    @Autowired
    private JdbcTemplate jdbc;

    private String 商品コード;
    private String 顧客番号の値;

    @BeforeEach
    void 用意する() {
        商品コード = 商品登録.登録する(
                        new 商品の内容(
                                new 商品名("紐づけ用ハム-" + UUID.randomUUID(), "はむ"),
                                new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                                new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                        new 単価(new 金額(1200)))
                .商品コード()
                .値();
        顧客番号の値 = 顧客登録.登録する(new 顧客名("紐づけ 太郎"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号().値();
    }

    @Test
    void 顧客を紐づけて確定すると購買履歴にすぐ出る() throws Exception {
        mockMvc.perform(確定(UUID.randomUUID().toString(), ",\"customerNumber\":\"" + 顧客番号の値 + "\""))
                .andExpect(status().isCreated());

        assertThat(履歴.照会する(new 顧客番号(顧客番号の値), 10).初回である()).isFalse();
    }

    @Test
    void 匿名でも確定できて_顧客と支払手段は空のまま() throws Exception {
        String 確定要求ID = UUID.randomUUID().toString();

        mockMvc.perform(確定(確定要求ID, "")).andExpect(status().isCreated());

        assertThat(jdbc.queryForObject(
                "SELECT COALESCE(\"顧客コード\", '-') || ':' || COALESCE(CAST(\"支払手段\" AS VARCHAR), '-')"
                        + " FROM \"店頭販売データ\" WHERE \"確定要求ID\" = CAST(? AS UUID)",
                String.class, 確定要求ID)).isEqualTo("-:-");
    }

    @Test
    void 支払手段を記録できる() throws Exception {
        String 確定要求ID = UUID.randomUUID().toString();

        mockMvc.perform(確定(確定要求ID, ",\"paymentMethod\":\"キャッシュレス\"")).andExpect(status().isCreated());

        assertThat(jdbc.queryForObject(
                "SELECT CAST(\"支払手段\" AS VARCHAR) FROM \"店頭販売データ\" WHERE \"確定要求ID\" = CAST(? AS UUID)",
                String.class, 確定要求ID)).isEqualTo("キャッシュレス");
    }

    @Test
    void 存在しない顧客は断られ販売は記録されない() throws Exception {
        String 確定要求ID = UUID.randomUUID().toString();

        mockMvc.perform(確定(確定要求ID, ",\"customerNumber\":\"CST999998\""))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail").value("顧客が見つかりません"));

        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"店頭販売データ\" WHERE \"確定要求ID\" = CAST(? AS UUID)",
                Integer.class, 確定要求ID)).isZero();
    }

    @Test
    void 知らない支払手段は断られる() throws Exception {
        mockMvc.perform(確定(UUID.randomUUID().toString(), ",\"paymentMethod\":\"小切手\""))
                .andExpect(status().is(422));
    }

    @Test
    void 同じ確定要求で顧客を変えた再送は内容違いで断られる() throws Exception {
        String 確定要求ID = UUID.randomUUID().toString();
        mockMvc.perform(確定(確定要求ID, ",\"customerNumber\":\"" + 顧客番号の値 + "\"")).andExpect(status().isCreated());

        mockMvc.perform(確定(確定要求ID, "")).andExpect(status().isConflict());
        mockMvc.perform(確定(確定要求ID, ",\"customerNumber\":\"" + 顧客番号の値 + "\"")).andExpect(status().isCreated());
    }

    private MockHttpServletRequestBuilder 確定(String 確定要求ID, String 追加の項目) {
        return post("/api/v1/retail-sales")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"requestId\":\"" + 確定要求ID + "\",\"lines\":[{\"productCode\":\"" + 商品コード
                        + "\",\"quantity\":1}]" + 追加の項目 + "}");
    }
}
