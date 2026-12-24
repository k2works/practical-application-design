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
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の記録;
import java.time.LocalDate;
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

/** S-16 補充入庫（US-31）。タブレットで、完成品と使った原料を入れて記録する。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 補充入庫画面Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void US31_9f_画面は_在庫を管理する商品と保管場所と原料の行を出し_二重送信を防ぐ() throws Exception {
        String 肉 = 商品(商品区分.食肉);
        String 総菜 = 商品(商品区分.総菜);

        mockMvc.perform(get("/stock/productions/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("value=\"" + 肉 + "\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("value=\"" + 総菜 + "\""))))
                .andExpect(content().string(Matchers.containsString("value=\"FACTORY-COLD\"")))
                .andExpect(content().string(Matchers.containsString("name=\"materialProduct\"")))
                .andExpect(content().string(Matchers.containsString("production-submit.js")));
    }

    @Test
    void US31_9a_9b_記録すると_完成入庫番号とロット番号を持って入力の画面に戻る() throws Exception {
        String 製品 = 商品(商品区分.加工品);

        mockMvc.perform(入力(製品, "5", "2030-05-01", "LOT-SP1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stock/productions/new"))
                .andExpect(flash().attributeExists("produced"));
    }

    @Test
    void US31_9c_原料を使うと_使ったロットを結果に示す() throws Exception {
        String 原料 = 商品(商品区分.食肉);
        String 製品 = 商品(商品区分.加工品);
        入荷する(原料, "LOT-SRAW1", 10, 3);

        mockMvc.perform(入力(製品, "2", "2030-05-01", "LOT-SP2").param("materialProduct", 原料, "", "")
                        .param("materialQuantity", "4", "", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("produced"));
    }

    @Test
    void US31_9d_原料が足りないときは_不足を示して入力を残す() throws Exception {
        String 原料 = 商品(商品区分.食肉);
        String 製品 = 商品(商品区分.加工品);
        入荷する(原料, "LOT-SRAW2", 3, 3);

        mockMvc.perform(入力(製品, "2", "2030-05-01", "LOT-SP3").param("materialProduct", 原料, "", "")
                        .param("materialQuantity", "8", "", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("不足は 5")))
                .andExpect(content().string(Matchers.containsString("value=\"LOT-SP3\"")));
    }

    @Test
    void 入力の誤りは_理由を出す() throws Exception {
        String 製品 = 商品(商品区分.加工品);
        String 原料 = 商品(商品区分.食肉);

        mockMvc.perform(入力(製品, "abc", "2030-05-01", ""))
                .andExpect(content().string(Matchers.containsString("数量は数字で入力してください")));
        mockMvc.perform(入力(製品, "1", "2030-03-31", ""))
                .andExpect(content().string(Matchers.containsString("期限が切れています")));
        mockMvc.perform(入力(製品, "1", "", ""))
                .andExpect(content().string(Matchers.containsString("期限を入力")));
        mockMvc.perform(入力(製品, "1", "2030-05-01", "").param("materialProduct", 原料, "", "")
                        .param("materialQuantity", "", "", ""))
                .andExpect(content().string(Matchers.containsString("原料と数量は、両方")));
    }

    @Test
    void 同じロット番号の再送は断る() throws Exception {
        String 製品 = 商品(商品区分.加工品);
        mockMvc.perform(入力(製品, "1", "2030-05-01", "LOT-SDUP"));

        mockMvc.perform(入力(製品, "1", "2030-05-01", "LOT-SDUP"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("同じロット番号")));
    }

    private MockHttpServletRequestBuilder 入力(String 商品, String 数量, String 期限, String ロット) {
        return post("/stock/productions").with(csrf())
                .param("product", 商品)
                .param("quantity", 数量)
                .param("expiry", 期限)
                .param("lotNumber", ロット)
                .param("location", "FACTORY-COLD");
    }

    private void 入荷する(String 商品, String ロット, int 数量, int 期限までの日数) {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '補充入庫画面の仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", 仕入先);
        入荷記録.記録する(new 入荷の入力(
                仕入先, new 商品コード(商品), 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット,
                "FACTORY-COLD"));
    }

    private String 商品(商品区分 区分) {
        温度帯 温度 = 区分 == 商品区分.総菜 ? 温度帯.常温 : 温度帯.冷蔵;
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("補充入庫画面-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(区分, 販売単位.個数売り, 温度),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
