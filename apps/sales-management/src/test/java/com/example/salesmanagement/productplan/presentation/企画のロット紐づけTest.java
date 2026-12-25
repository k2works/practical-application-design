package com.example.salesmanagement.productplan.presentation;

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

/** 在庫のロットを商品企画へ紐づける（US-27、E4）。S-18 の行から入り、企画を選んで紐づける。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 企画のロット紐づけTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final String 企画 = "/product-plans";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 紐づけの画面は_ロットと企画の選択肢を出す() throws Exception {
        String 名称 = "選択肢の企画-" + UUID.randomUUID();
        String 商品 = 商品();
        起こす(名称);

        mockMvc.perform(get(企画 + "/lot-link").param("product", 商品).param("lot", "LOT-L0"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(名称)))
                .andExpect(content().string(Matchers.containsString("name=\"product\" value=\"" + 商品)))
                .andExpect(content().string(Matchers.containsString("LOT-L0")));
    }

    @Test
    void 紐づけると_企画の詳細に_ロットと残数と期限が出る() throws Exception {
        String 商品 = 商品();
        String ロット = "LOT-" + UUID.randomUUID().toString().substring(0, 8);
        入荷する(商品, ロット, 12, 9);
        String 詳細 = 起こす("紐づけの企画-" + UUID.randomUUID());

        mockMvc.perform(post(詳細 + "/lots").with(csrf()).param("product", 商品).param("lot", ロット))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get(詳細))
                .andExpect(content().string(Matchers.containsString(ロット)))
                .andExpect(content().string(Matchers.containsString(">12<")))
                .andExpect(content().string(Matchers.containsString("2030-04-10")));
    }

    @Test
    void 同じロットを複数の企画に紐づけてよい_同じ企画へ2回は断る() throws Exception {
        String 商品 = 商品();
        String ロット = "LOT-" + UUID.randomUUID().toString().substring(0, 8);
        入荷する(商品, ロット, 5, 9);
        String 一つ目 = 起こす("一つ目-" + UUID.randomUUID());
        String 二つ目 = 起こす("二つ目-" + UUID.randomUUID());
        mockMvc.perform(post(一つ目 + "/lots").with(csrf()).param("product", 商品).param("lot", ロット));

        mockMvc.perform(post(二つ目 + "/lots").with(csrf()).param("product", 商品).param("lot", ロット))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post(一つ目 + "/lots").with(csrf()).param("product", 商品).param("lot", ロット))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("すでに紐づいています")));
    }

    @Test
    void ないロットは_メッセージで断る() throws Exception {
        String 商品 = 商品();
        String 詳細 = 起こす("ないロット-" + UUID.randomUUID());

        mockMvc.perform(post(詳細 + "/lots").with(csrf()).param("product", 商品).param("lot", "LOT-NONE"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("LOT-NONE（")));
    }

    @Test
    void 見送った企画には_紐づけられない() throws Exception {
        String 商品 = 商品();
        String ロット = "LOT-" + UUID.randomUUID().toString().substring(0, 8);
        入荷する(商品, ロット, 5, 9);
        String 詳細 = 起こす("見送り-" + UUID.randomUUID());
        mockMvc.perform(post(詳細 + "/reject").with(csrf()).param("reason", "やめる"));

        mockMvc.perform(post(詳細 + "/lots").with(csrf()).param("product", 商品).param("lot", ロット))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("見送った企画には")));
    }

    private String 起こす(String 名称) throws Exception {
        return mockMvc.perform(post(企画).with(csrf()).param("name", 名称).param("aim", "使い切る").param("channel", "店頭"))
                .andExpect(redirectedUrlPattern("/product-plans/PLAN*"))
                .andReturn().getResponse().getRedirectedUrl();
    }

    private void 入荷する(String 商品, String ロット, int 数量, int 期限までの日数) {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '紐づけの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", 仕入先);
        入荷記録.記録する(new 入荷の入力(
                仕入先, new 商品コード(商品), 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット, "FACTORY-COLD"));
    }

    private String 商品() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("紐づけ-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度帯.冷凍),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
