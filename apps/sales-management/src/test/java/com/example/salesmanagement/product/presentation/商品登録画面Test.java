package com.example.salesmanagement.product.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.product.application.商品の照会;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
    private MockMvc mockMvc;

    @Autowired
    private 商品の照会 照会;

    @Test
    void 画面には加工品で選べる販売単位と温度帯だけが出る() throws Exception {
        mockMvc.perform(get("/products/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("value=\"冷凍\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("value=\"常温\""))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("value=\"計量売り\""))));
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

        assertThat(照会.店頭で販売できる商品を探す(名称)).hasSize(1);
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

        assertThat(照会.店頭で販売できる商品を探す(名称)).isEmpty();
    }

    private static MockHttpServletRequestBuilder 登録(String 名称, String 単価) {
        return post("/products").with(csrf())
                .param("name", 名称)
                .param("kana", "はむ")
                .param("saleUnit", "個数売り")
                .param("temperatureZone", "冷蔵")
                .param("taxType", "外税")
                .param("taxRateType", "軽減税率")
                .param("rounding", "切り捨て")
                .param("retailUnitPrice", 単価);
    }
}
