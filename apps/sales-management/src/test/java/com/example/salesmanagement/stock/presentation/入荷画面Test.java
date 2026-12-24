package com.example.salesmanagement.stock.presentation;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** S-14 入荷登録（US-30）。タブレットで、数量と期限を入れて確定する。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 入荷画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 入荷の画面は_在庫を管理する商品と仕入先と保管場所を選ばせ_二重送信を防ぐ() throws Exception {
        String 肉 = 商品(商品区分.食肉, 温度帯.冷蔵);
        String 総菜 = 商品(商品区分.総菜, 温度帯.常温);
        String 仕入先 = 仕入先();

        mockMvc.perform(get("/stock/arrivals/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("value=\"" + 肉 + "\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("value=\"" + 総菜 + "\""))))
                .andExpect(content().string(Matchers.containsString("value=\"" + 仕入先 + "\"")))
                .andExpect(content().string(Matchers.containsString("value=\"FACTORY-COLD\"")))
                .andExpect(content().string(Matchers.containsString("arrival-submit.js")));
    }

    @Test
    void 確定すると_入荷番号とロット番号を持って入力の画面に戻る() throws Exception {
        String 肉 = 商品(商品区分.食肉, 温度帯.冷蔵);

        mockMvc.perform(入力(肉, "10", "10", "2030-04-10", "LOT-S1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stock/arrivals/new"))
                .andExpect(flash().attributeExists("recorded"));
    }

    @Test
    void 入力の誤りは_理由を出して入力を残す() throws Exception {
        String 肉 = 商品(商品区分.食肉, 温度帯.冷蔵);

        mockMvc.perform(入力(肉, "10", "11", "2030-04-10", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("入荷数量を超えています")))
                .andExpect(content().string(Matchers.containsString("value=\"11\"")));
    }

    @Test
    void 期限切れの受領と_数字でない数量は断る() throws Exception {
        String 肉 = 商品(商品区分.食肉, 温度帯.冷蔵);

        mockMvc.perform(入力(肉, "10", "10", "2030-03-31", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("不受領にしてください")));
        mockMvc.perform(入力(肉, "abc", "10", "2030-04-10", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("数量は数字で入力してください")));
    }

    @Test
    void 同じロット番号の再送は断る() throws Exception {
        String 肉 = 商品(商品区分.食肉, 温度帯.冷蔵);
        mockMvc.perform(入力(肉, "10", "10", "2030-04-10", "LOT-DUP-S"));

        mockMvc.perform(入力(肉, "10", "10", "2030-04-10", "LOT-DUP-S"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("同じロット番号")));
    }

    private MockHttpServletRequestBuilder 入力(
            String 商品, String 入荷数量, String 受入数量, String 期限, String ロット) {
        return post("/stock/arrivals").with(csrf())
                .param("supplier", 仕入先())
                .param("product", 商品)
                .param("quantity", 入荷数量)
                .param("accepted", 受入数量)
                .param("expiry", 期限)
                .param("reason", "")
                .param("lotNumber", ロット)
                .param("location", "FACTORY-COLD");
    }

    private String 仕入先() {
        String コード = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '入荷画面の仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", コード);
        return コード;
    }

    private String 商品(商品区分 区分, 温度帯 温度) {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("入荷画面-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(区分, 販売単位.個数売り, 温度),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
