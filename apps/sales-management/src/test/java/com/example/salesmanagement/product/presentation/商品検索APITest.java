package com.example.salesmanagement.product.presentation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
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
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 商品検索APITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 登録;

    @Test
    void 名称の一部で販売単位と現在の単価を返す() throws Exception {
        商品 生ハム = 登録.登録する(
                new 商品の内容(
                        new 商品名("検索用の生ハム", "なまはむ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(980)));

        mockMvc.perform(get("/api/v1/products").param("name", "用の生"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].productCode").value(生ハム.商品コード().値()))
                .andExpect(jsonPath("$[0].name").value("検索用の生ハム"))
                .andExpect(jsonPath("$[0].saleUnit").value("個数売り"))
                .andExpect(jsonPath("$[0].unitPrice").value(980))
                .andExpect(jsonPath("$[0].taxType").value("外税"));
    }

    @Test
    void パーセントと下線は文字として探す() throws Exception {
        String 印 = UUID.randomUUID().toString().substring(0, 8);
        登録する(印 + "の100%ハム");
        登録する(印 + "の100円引ハム");
        登録する(印 + "のA_Bハム");
        登録する(印 + "のAxBハム");

        mockMvc.perform(get("/api/v1/products").param("name", 印 + "の100%"))
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/v1/products").param("name", 印 + "のA_B"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    private void 登録する(String 名称) {
        登録.登録する(
                new 商品の内容(
                        new 商品名(名称, "はむ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(100)));
    }

    @Test
    void 該当が無ければ空の一覧() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("name", "存在しない%_"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithAnonymousUser
    void ログインしないと使えない() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("name", "ハム")).andExpect(status().isUnauthorized());
    }
}
