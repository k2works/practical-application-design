package com.example.salesmanagement.retail.presentation;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class 店頭販売APITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 登録;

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
                .andExpect(jsonPath("$.detail").value("個数は 1 以上で入力してください"));
    }

    private static MockHttpServletRequestBuilder 評価(String 明細) {
        return post("/api/v1/retail-sales/preview")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"lines\":" + 明細 + "}");
    }
}
