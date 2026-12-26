package com.example.salesmanagement.ecorder.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.ecorder.application.EC注文の取込;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** S-23 EC 注文の一覧と、S-23b EC 商品の対応表（US-36）。個人情報は一覧に出さない。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class EC注文画面Test {

    private static final String 顧客の氏名 = "画面テスト 太郎";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC注文リポジトリ 注文;

    private EC注文番号 保留の注文を作る(String EC商品) {
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る(顧客の氏名, "screen@example.com", "090-1234-5678", true),
                List.of(EC注文明細.作る(EC商品, 1, 500)));
        取込.取り込む(番号, 内容);
        return 番号;
    }

    @Test
    void 一覧に注文番号と状態が出て_顧客の個人情報は出ない() throws Exception {
        EC注文番号 番号 = 保留の注文を作る("SKU-" + UUID.randomUUID());

        mockMvc.perform(get("/ec-orders"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(番号.値())))
                .andExpect(content().string(Matchers.containsString("保留")))
                .andExpect(content().string(Matchers.not(Matchers.containsString(顧客の氏名))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("screen@example.com"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("090-1234-5678"))));
    }

    @Test
    void 対応の画面に_対応の無い商品が出る() throws Exception {
        String 商品 = "SKU-" + UUID.randomUUID();
        保留の注文を作る(商品);

        mockMvc.perform(get("/ec-product-mappings"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(商品)))
                .andExpect(content().string(Matchers.containsString("name=\"ecProduct\"")))
                .andExpect(content().string(Matchers.containsString("name=\"product\"")));
    }

    @Test
    void 対応を登録すると_保留の注文が取込済になり_件数を知らせる() throws Exception {
        String 商品 = "SKU-" + UUID.randomUUID();
        EC注文番号 番号 = 保留の注文を作る(商品);

        mockMvc.perform(post("/ec-product-mappings").with(csrf())
                        .param("ecProduct", 商品).param("product", "PD000001"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ec-product-mappings?registered=1"));

        assertThat(注文.探す(番号).orElseThrow().状態()).isEqualTo(EC注文の状態.取込済);
        mockMvc.perform(get("/ec-product-mappings").param("registered", "1"))
                .andExpect(content().string(Matchers.containsString("1 件の注文を取り込みました")));
    }

    @Test
    void 実在しない商品コードは_誤りを出して_入力を残す() throws Exception {
        String 商品 = "SKU-" + UUID.randomUUID();
        EC注文番号 番号 = 保留の注文を作る(商品);

        mockMvc.perform(post("/ec-product-mappings").with(csrf())
                        .param("ecProduct", 商品).param("product", "NOPE-0000"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("商品が見つかりません")))
                .andExpect(content().string(Matchers.containsString(商品)));

        assertThat(注文.探す(番号).orElseThrow().状態()).isEqualTo(EC注文の状態.保留);
    }
}
