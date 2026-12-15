package com.example.salesmanagement.product.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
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
import java.time.Clock;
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

/** S-08 商品の画面で、販路別の価格を見て、追加する（US-02）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 商品画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock 時計;

    @Test
    void 商品の価格を販路と適用期間つきで表示する() throws Exception {
        商品 商品 = 商品を登録する();

        mockMvc.perform(get("/products/" + 商品.商品コード().値()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(商品.内容().名称().名称())))
                .andExpect(content().string(Matchers.containsString("直営小売")))
                .andExpect(content().string(Matchers.containsString("1200")))
                .andExpect(content().string(Matchers.containsString("単価を追加")));
    }

    @Test
    void 価格を追加すると画面へ戻り前の価格が閉じる() throws Exception {
        商品 商品 = 商品を登録する();
        LocalDate 開始日 = LocalDate.now(時計).plusDays(30);

        mockMvc.perform(価格を送る(商品, "1300", 開始日.toString()))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/products/" + 商品.商品コード().値() + "?added"));

        mockMvc.perform(get("/products/" + 商品.商品コード().値()))
                .andExpect(content().string(Matchers.containsString("1300")))
                .andExpect(content().string(Matchers.containsString(開始日.minusDays(1).toString())));
    }

    @Test
    void 重なる価格は理由を出して何も保存しない() throws Exception {
        商品 商品 = 商品を登録する();
        mockMvc.perform(価格を送る(商品, "1300", LocalDate.now(時計).plusDays(30).toString()));

        mockMvc.perform(価格を送る(商品, "1100", LocalDate.now(時計).plusDays(15).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("重なり")));

        assertThat(価格の行数(商品)).isEqualTo(2);
    }

    @Test
    void 過去の日付は理由を出して保存しない() throws Exception {
        商品 商品 = 商品を登録する();

        mockMvc.perform(価格を送る(商品, "1100", LocalDate.now(時計).minusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("過去")));

        assertThat(価格の行数(商品)).isEqualTo(1);
    }

    @Test
    void 金額や日付の入力の誤りは理由を出す() throws Exception {
        商品 商品 = 商品を登録する();

        mockMvc.perform(価格を送る(商品, "百円", LocalDate.now(時計).plusDays(5).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("1 円以上の整数")));
        mockMvc.perform(価格を送る(商品, "1300", "あした"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("適用開始日")));

        assertThat(価格の行数(商品)).isEqualTo(1);
    }

    @Test
    void 詳細に更新と販売終了の入力がある() throws Exception {
        商品 商品 = 商品を登録する();

        mockMvc.perform(get("/products/" + 商品.商品コード().値()))
                .andExpect(content().string(Matchers.containsString("商品を更新")))
                .andExpect(content().string(Matchers.containsString("販売終了にする")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("削除"))));
    }

    @Test
    void 更新すると画面へ戻り新しい内容が表示される() throws Exception {
        商品 商品 = 商品を登録する();

        mockMvc.perform(更新を送る(商品, "更新後の名称", "冷凍"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/products/" + 商品.商品コード().値() + "?updated"));

        mockMvc.perform(get("/products/" + 商品.商品コード().値()).param("updated", ""))
                .andExpect(content().string(Matchers.containsString("更新後の名称")))
                .andExpect(content().string(Matchers.containsString("更新しました")));
    }

    @Test
    void 更新の入力が誤りなら理由を出して保存しない() throws Exception {
        商品 商品 = 商品を登録する();

        mockMvc.perform(更新を送る(商品, " ", "冷蔵"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("商品名")));
        mockMvc.perform(更新を送る(商品, "名称", "常温"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("選べません")));
        mockMvc.perform(更新を送る(商品, "名称", "冷蔵").param("cost", "原価"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("原価")));

        mockMvc.perform(get("/products/" + 商品.商品コード().値()))
                .andExpect(content().string(Matchers.containsString(商品.内容().名称().名称())));
    }

    @Test
    void 販売終了日を設定すると画面に表示される() throws Exception {
        商品 商品 = 商品を登録する();
        LocalDate 終了日 = LocalDate.now(時計).plusDays(5);

        mockMvc.perform(販売終了を送る(商品, 終了日.toString()))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/products/" + 商品.商品コード().値() + "?ended"));

        mockMvc.perform(get("/products/" + 商品.商品コード().値()).param("ended", ""))
                .andExpect(content().string(Matchers.containsString(終了日.toString())))
                .andExpect(content().string(Matchers.containsString("販売終了日を設定しました")));
    }

    @Test
    void 過去や誤りの販売終了日は理由を出して保存しない() throws Exception {
        商品 商品 = 商品を登録する();

        mockMvc.perform(販売終了を送る(商品, LocalDate.now(時計).minusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("過去")));
        mockMvc.perform(販売終了を送る(商品, "あした"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("販売終了日")));
    }

    @Test
    void 存在しない商品は見つからない() throws Exception {
        mockMvc.perform(get("/products/PD999999")).andExpect(status().isNotFound());
    }

    private MockHttpServletRequestBuilder 更新を送る(商品 商品, String 名称, String 温度帯) {
        return post("/products/" + 商品.商品コード().値())
                .with(csrf())
                .param("name", 名称)
                .param("reading", "よみ")
                .param("spec", "150g")
                .param("cost", "800")
                .param("temperature", 温度帯);
    }

    private MockHttpServletRequestBuilder 販売終了を送る(商品 商品, String 終了日) {
        return post("/products/" + 商品.商品コード().値() + "/end-of-sale")
                .with(csrf())
                .param("endDate", 終了日);
    }

    private MockHttpServletRequestBuilder 価格を送る(商品 商品, String 単価, String 開始日) {
        return post("/products/" + 商品.商品コード().値() + "/prices")
                .with(csrf())
                .param("channel", "直営小売")
                .param("unitPrice", 単価)
                .param("startDate", 開始日);
    }

    private int 価格の行数(商品 商品) {
        Integer 件数 = jdbc.queryForObject(
                "SELECT count(*) FROM \"販路別販売単価\" WHERE \"商品コード\" = ?", Integer.class, 商品.商品コード().値());
        return 件数 == null ? 0 : 件数;
    }

    private 商品 商品を登録する() {
        return 登録.登録する(
                new 商品の内容(
                        new 商品名("商品画面のテスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(1200)));
    }
}
