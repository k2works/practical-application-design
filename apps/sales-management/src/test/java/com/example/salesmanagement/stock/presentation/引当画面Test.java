package com.example.salesmanagement.stock.presentation;

import static org.assertj.core.api.Assertions.assertThat;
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
import com.example.salesmanagement.stock.application.引当の依頼;
import com.example.salesmanagement.stock.application.引当の記録;
import com.example.salesmanagement.stock.domain.呼び出し元;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** S-15 引当・出庫（US-32）。タブレットで、商品と数量から候補を見て確定し、出庫・取消する。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 引当画面Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 引当の記録 引当記録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void US32_8d_引当の画面は_在庫を管理する商品と用途を選ばせ_二重送信を防ぐ() throws Exception {
        String 肉 = 商品(商品区分.食肉);
        String 総菜 = 商品(商品区分.総菜);

        mockMvc.perform(get("/stock/allocations/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("value=\"" + 肉 + "\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("value=\"" + 総菜 + "\""))))
                .andExpect(content().string(Matchers.containsString("allocation-submit.js")));
    }

    @Test
    void EC注文の引当は_在庫の画面から出庫も取消もできず_EC出荷の画面を案内する() throws Exception {
        String 肉 = 商品(商品区分.食肉);
        入荷する(肉, "LOT-EC1", 10, 3);
        String 番号 = 引当記録.引当を求める(new 引当の依頼(new 商品コード(肉), 2,
                new 呼び出し元("EC注文", "EC-" + UUID.randomUUID().toString().substring(0, 8)))).引当().get(0).番号().値();

        for (String 操作 : new String[] {"ship", "cancel"}) {
            mockMvc.perform(post("/stock/allocations/" + 番号 + "/" + 操作).with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(content().string(Matchers.containsString("EC 注文の引当は、EC 出荷の画面から操作してください")));
        }
        mockMvc.perform(get("/stock/allocations/" + 番号))
                .andExpect(content().string(Matchers.containsString("引当済み")));
    }

    @Test
    void US32_1a_確定の前に_候補と割り当てを見せる() throws Exception {
        String 肉 = 商品(商品区分.食肉);
        入荷する(肉, "LOT-V1", 5, 3);
        入荷する(肉, "LOT-V2", 9, 6);

        mockMvc.perform(見込み(肉, "7"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("LOT-V1")))
                .andExpect(content().string(Matchers.containsString("LOT-V2")))
                .andExpect(content().string(Matchers.containsString("確定する")));
    }

    @Test
    void US32_4a_足りないときは_不足数量を見せ_確定させない() throws Exception {
        String 肉 = 商品(商品区分.食肉);
        入荷する(肉, "LOT-V3", 3, 3);

        mockMvc.perform(見込み(肉, "8"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("不足は 5")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("確定する"))));
    }

    @Test
    void US32_2a_3a_5a_確定し_出庫し_取り消す() throws Exception {
        String 肉 = 商品(商品区分.食肉);
        入荷する(肉, "LOT-V4", 10, 3);

        String 番号 = 確定する(肉, "4");
        mockMvc.perform(get("/stock/allocations/" + 番号))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("引当済み")))
                .andExpect(content().string(Matchers.containsString("LOT-V4")));
        mockMvc.perform(post("/stock/allocations/" + 番号 + "/ship").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stock/allocations/" + 番号));
        mockMvc.perform(get("/stock/allocations/" + 番号))
                .andExpect(content().string(Matchers.containsString("出庫済")));
        mockMvc.perform(post("/stock/allocations/" + 番号 + "/cancel").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("出庫済の引当は取り消せません")));

        String 戻す = 確定する(肉, "2");
        mockMvc.perform(post("/stock/allocations/" + 戻す + "/cancel").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/stock/allocations/" + 戻す))
                .andExpect(content().string(Matchers.containsString("取消")));
    }

    @Test
    void US32_再送_同じ識別子の確定が二度届いても_1回分だけ引き当て_同じ番号を返す() throws Exception {
        String 肉 = 商品(商品区分.食肉);
        入荷する(肉, "LOT-V9", 10, 3);
        String 識別子 = UUID.randomUUID().toString();

        String 一回目 = 番号を取り出す(mockMvc.perform(確定(肉, "4").param("requestId", 識別子)).andReturn());
        String 二回目 = 番号を取り出す(mockMvc.perform(確定(肉, "4").param("requestId", 識別子)).andReturn());

        assertThat(二回目).as("再送は、先の結果を返す").isEqualTo(一回目);
        Integer 履歴 = jdbc.queryForObject("SELECT COUNT(*) FROM \"入出庫履歴データ\" h "
                + "JOIN \"在庫ロット\" l ON l.\"ID\" = h.\"在庫ロットID\" "
                + "WHERE l.\"商品コード\" = ? AND h.\"移動区分\" = '引当'", Integer.class, 肉);
        assertThat(履歴).as("引当の履歴は 1 回分").isEqualTo(1);
    }

    @SuppressWarnings("unchecked")
    private static String 番号を取り出す(MvcResult 結果) {
        return ((java.util.List<String>) 結果.getFlashMap().get("allocated")).get(0);
    }
    @Test
    void US32_8c_数字でない数量と存在しない引当番号は_理由を出す() throws Exception {
        String 肉 = 商品(商品区分.食肉);

        mockMvc.perform(見込み(肉, "abc"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("数量は数字で入力してください")));
        mockMvc.perform(get("/stock/allocations/ALLOC-NONE"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("引当が見つかりません")));
    }

    @Test
    void US32_内容の画面は_商品名を出し_出庫と取消に確認を付ける() throws Exception {
        String 肉 = 商品(商品区分.食肉);
        入荷する(肉, "LOT-V5", 10, 3);
        String 番号 = 確定する(肉, "4");

        mockMvc.perform(get("/stock/allocations/" + 番号))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("引当画面-")))
                .andExpect(content().string(Matchers.containsString("data-confirm=\"出庫します。よろしいですか\"")))
                .andExpect(content().string(Matchers.containsString("data-confirm=\"引当を取り消します。よろしいですか\"")));
    }

    @Test
    void US32_引当番号を入れて内容を開く_空や存在しない番号は理由を出す() throws Exception {
        String 肉 = 商品(商品区分.食肉);
        入荷する(肉, "LOT-V6", 10, 3);
        String 番号 = 確定する(肉, "1");

        mockMvc.perform(get("/stock/allocations/open").param("number", " " + 番号 + " "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stock/allocations/" + 番号));
        mockMvc.perform(get("/stock/allocations/open").param("number", " "))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("引当番号を入力してください")));
        mockMvc.perform(get("/stock/allocations/new"))
                .andExpect(content().string(Matchers.containsString("name=\"number\"")));
    }

    private String 確定する(String 商品, String 数量) throws Exception {
        var 結果 = mockMvc.perform(確定(商品, 数量))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stock/allocations/new"))
                .andExpect(flash().attributeExists("allocated"))
                .andReturn();
        @SuppressWarnings("unchecked")
        var 番号 = (java.util.List<String>) 結果.getFlashMap().get("allocated");
        return 番号.get(0);
    }

    private MockHttpServletRequestBuilder 見込み(String 商品, String 数量) {
        return post("/stock/allocations/preview").with(csrf())
                .param("product", 商品).param("quantity", 数量)
                .param("purposeType", "出庫指示").param("purposeNumber", "SHIP-1");
    }

    private MockHttpServletRequestBuilder 確定(String 商品, String 数量) {
        return post("/stock/allocations").with(csrf())
                .param("product", 商品).param("quantity", 数量)
                .param("purposeType", "出庫指示").param("purposeNumber", "SHIP-1");
    }

    private void 入荷する(String 商品, String ロット, int 数量, int 期限までの日数) {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '引当画面の仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", 仕入先);
        入荷記録.記録する(new 入荷の入力(
                仕入先, new 商品コード(商品), 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット,
                "FACTORY-COLD"));
    }

    private String 商品(商品区分 区分) {
        温度帯 温度 = 区分 == 商品区分.総菜 ? 温度帯.常温 : 温度帯.冷蔵;
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("引当画面-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(区分, 販売単位.個数売り, 温度),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
