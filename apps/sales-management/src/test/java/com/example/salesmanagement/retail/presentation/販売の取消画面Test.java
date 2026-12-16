package com.example.salesmanagement.retail.presentation;

import static org.assertj.core.api.Assertions.assertThat;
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
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.time.Clock;
import java.time.LocalDateTime;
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

/** 販売の取消（S-03）。当日は店舗スタッフ以上、前日以前は専務だけ。取消と拒否は監査に残る（US-14）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 販売の取消画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private Clock 時計;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    @WithMockUser("staff")
    void 当日の販売を一覧に示し_選んで理由つきで取り消すと取消済みになる() throws Exception {
        String 番号 = 今日の販売を仕込む();

        mockMvc.perform(get("/retail-sales/cancel"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(番号)))
                .andExpect(content().string(Matchers.containsString("匿名")))
                .andExpect(content().string(Matchers.containsString("864 円")))
                .andExpect(content().string(Matchers.containsString("仕込みの商品")));
        mockMvc.perform(get("/retail-sales/cancel").param("selected", 番号))
                .andExpect(content().string(Matchers.containsString("取消の理由")))
                .andExpect(content().string(Matchers.containsString("合計 864 円")))
                .andExpect(content().string(Matchers.containsString("明細")))
                .andExpect(content().string(Matchers.containsString("800 円")));

        mockMvc.perform(post("/retail-sales/cancel").with(csrf())
                        .param("number", 番号).param("reason", "入力の誤り"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/retail-sales/cancel?*cancelled=" + 番号));

        mockMvc.perform(get("/retail-sales/cancel").param("cancelled", 番号))
                .andExpect(content().string(Matchers.containsString("取消済み")))
                .andExpect(content().string(Matchers.containsString("取り消しました")));
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"売上データ\" WHERE \"伝票区分\" = CAST('赤伝' AS \"伝票区分\")"
                        + " AND \"元伝票番号\" = ?", Integer.class, "S-" + 番号.substring(3))).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"監査ログデータ\" WHERE \"操作\" = '取消' AND \"レコードID\" = ?"
                        + " AND \"備考\" = '理由：入力の誤り'", Integer.class, 番号)).isEqualTo(1);
    }

    @Test
    @WithMockUser("staff")
    void 理由なしとその他の備考なしは取り消せず理由を示す() throws Exception {
        String 番号 = 今日の販売を仕込む();

        mockMvc.perform(post("/retail-sales/cancel").with(csrf()).param("number", 番号).param("reason", ""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(Matchers.containsString("取消の理由を選んでください")));
        mockMvc.perform(post("/retail-sales/cancel").with(csrf()).param("number", 番号).param("reason", "その他"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(Matchers.containsString("備考を入力してください")));
    }

    @Test
    @WithMockUser("staff")
    void 後入力の販売は一覧で印が付き_ふつうの販売には付かない() throws Exception {
        String 後入力 = 今日の販売を仕込む();
        String ふつう = 今日の販売を仕込む();
        jdbc.update("UPDATE \"店頭販売データ\" SET \"後入力\" = TRUE WHERE \"店頭販売番号\" = ?", 後入力);

        String 画面 = mockMvc.perform(get("/retail-sales/cancel"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(行(画面, 後入力)).contains("後入力");
        assertThat(行(画面, ふつう)).doesNotContain("後入力");
    }

    @Test
    @WithMockUser("staff")
    void 店舗スタッフは前日以前の販売を取り消せず_拒否が監査に残る() throws Exception {
        String 番号 = 前日の販売を仕込む();

        mockMvc.perform(get("/retail-sales/cancel").param("date", 前日().toString()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/retail-sales/cancel").with(csrf())
                        .param("number", 番号).param("reason", "客の都合"))
                .andExpect(status().isForbidden());

        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"店頭販売取消データ\" c JOIN \"店頭販売データ\" s ON s.\"ID\" = c.\"店頭販売ID\""
                        + " WHERE s.\"店頭販売番号\" = ?", Integer.class, 番号)).isZero();
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"監査ログデータ\" WHERE \"操作\" = '拒否' AND \"レコードID\" = ?",
                Integer.class, 番号)).isEqualTo(1);
    }

    @Test
    @WithMockUser("senmu")
    void 専務は日付を指定して前日以前の販売を取り消せる() throws Exception {
        String 番号 = 前日の販売を仕込む();

        mockMvc.perform(get("/retail-sales/cancel").param("date", 前日().toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(番号)));
        mockMvc.perform(post("/retail-sales/cancel").with(csrf())
                        .param("number", 番号).param("reason", "商品の誤り").param("date", 前日().toString()))
                .andExpect(status().is3xxRedirection());

        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"店頭販売取消データ\" c JOIN \"店頭販売データ\" s ON s.\"ID\" = c.\"店頭販売ID\""
                        + " WHERE s.\"店頭販売番号\" = ?", Integer.class, 番号)).isEqualTo(1);
    }

    @Test
    @WithMockUser("staff")
    void 店舗スタッフの画面には日付の欄を出さない() throws Exception {
        mockMvc.perform(get("/retail-sales/cancel"))
                .andExpect(content().string(Matchers.not(Matchers.containsString("name=\"date\""))));
    }

    @Test
    @WithMockUser("senmu")
    void 専務の画面には日付の欄を出す() throws Exception {
        mockMvc.perform(get("/retail-sales/cancel"))
                .andExpect(content().string(Matchers.containsString("name=\"date\"")));
    }

    private java.time.LocalDate 前日() {
        return java.time.LocalDate.now(時計).minusDays(1);
    }

    private static String 行(String 画面, String 番号) {
        int 開始 = 画面.indexOf("<td>" + 番号 + "</td>");
        assertThat(開始).isGreaterThanOrEqualTo(0);
        return 画面.substring(開始, 画面.indexOf("</tr>", 開始));
    }

    private String 今日の販売を仕込む() {
        return 販売の仕込み.仕込む(jdbc, 商品を登録する(), LocalDateTime.now(時計));
    }

    private String 前日の販売を仕込む() {
        return 販売の仕込み.仕込む(jdbc, 商品を登録する(), LocalDateTime.now(時計).minusDays(1));
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("取消の画面の商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
