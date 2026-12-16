package com.example.salesmanagement.proposal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** 提案記録の画面（S-06）。顧客の詳細または販売の直後から開き、記録して、反応を追記する（US-16、09）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class 提案記録画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock 時計;

    @Test
    void 顧客がなければ顧客を選ぶよう案内する() throws Exception {
        mockMvc.perform(get("/proposals"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("顧客の詳細から")));
    }

    @Test
    void 顧客を選んで開いたことは閲覧として監査に残る() throws Exception {
        String 顧客 = 顧客を登録する();

        mockMvc.perform(get("/proposals").param("customer", 顧客)).andExpect(status().isOk());

        org.assertj.core.api.Assertions.assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"操作\" = '閲覧' AND \"テーブル名\" = '提案履歴データ'"
                        + " AND \"レコードID\" = ?", Integer.class, 顧客)).isEqualTo(1);
    }

    @Test
    void 開くと顧客番号と入力の欄と注意書きが出る() throws Exception {
        String 顧客 = 顧客を登録する();
        String 商品 = 商品を登録する();

        mockMvc.perform(get("/proposals").param("customer", 顧客))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("顧客番号 " + 顧客)))
                .andExpect(content().string(Matchers.containsString("name=\"requestId\"")))
                .andExpect(content().string(Matchers.containsString("value=\"" + 商品 + "\"")))
                .andExpect(content().string(Matchers.containsString("氏名・電話番号は書かないでください")));
    }

    @Test
    void 顧客番号のとなりに氏名を表示する() throws Exception {
        String 顧客 = 顧客を登録する();

        mockMvc.perform(get("/proposals").param("customer", 顧客))
                .andExpect(content().string(Matchers.containsString("顧客番号 " + 顧客)))
                .andExpect(content().string(Matchers.containsString("提案画面 花子")));
    }

    @Test
    void 登録のない番号では氏名を出さない() throws Exception {
        mockMvc.perform(get("/proposals").param("customer", "CST-NONE-0000"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("提案画面 花子"))));
    }

    @Test
    void 氏名は監査の備考にも提案の記録にも残らない() throws Exception {
        String 顧客 = 顧客を登録する();
        String 商品 = 商品を登録する();

        mockMvc.perform(get("/proposals").param("customer", 顧客)).andExpect(status().isOk());
        mockMvc.perform(記録(顧客, 商品, "焼く", "喜んだ")).andExpect(status().is3xxRedirection());

        org.assertj.core.api.Assertions.assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"備考\" LIKE '%提案画面 花子%'", Integer.class)).isZero();
        org.assertj.core.api.Assertions.assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"提案反応データ\" WHERE \"メモ\" LIKE '%提案画面 花子%'", Integer.class)).isZero();
    }

    @Test
    void 販売を引き継いで開くと購入なしを選べる() throws Exception {
        String 顧客 = 顧客を登録する();

        mockMvc.perform(get("/proposals").param("customer", 顧客).param("sale", "TS-20300401-0001"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("今日の販売：TS-20300401-0001")))
                .andExpect(content().string(Matchers.containsString("name=\"noPurchase\"")));
    }

    @Test
    void 販売を引き継ぐと_その販売の商品が選ばれた状態で開く() throws Exception {
        String 顧客 = 顧客を登録する();
        String 商品 = 商品を登録する();
        String 販売 = 顧客の販売(顧客, 商品);

        mockMvc.perform(get("/proposals").param("customer", 顧客).param("sale", 販売))
                .andExpect(content().string(Matchers.containsString("value=\"" + 商品 + "\" selected")));
    }

    @Test
    void 別の顧客の販売は引き継がず_商品を選ばない状態で開く() throws Exception {
        String 商品 = 商品を登録する();
        String 他人の販売 = 顧客の販売(顧客を登録する(), 商品);

        mockMvc.perform(get("/proposals").param("customer", 顧客を登録する()).param("sale", 他人の販売))
                .andExpect(content().string(Matchers.not(Matchers.containsString("value=\"" + 商品 + "\" selected"))));
    }

    @Test
    void 記録すると履歴に商品と反応が出て_反応を追記できる() throws Exception {
        String 顧客 = 顧客を登録する();
        String 商品 = 商品を登録する();

        mockMvc.perform(記録(顧客, 商品, "焼く", "喜んだ"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/proposals?customer=" + 顧客 + "&done=PR*"));

        String 番号 = jdbc.queryForObject(
                "SELECT \"提案番号\" FROM \"提案履歴データ\" WHERE \"顧客コード\" = ?", String.class, 顧客);
        mockMvc.perform(get("/proposals").param("customer", 顧客).param("done", 番号))
                .andExpect(content().string(Matchers.containsString(番号 + " を記録しました")))
                .andExpect(content().string(Matchers.containsString("焼く")))
                .andExpect(content().string(Matchers.containsString("喜んだ")));

        mockMvc.perform(post("/proposals/" + 番号 + "/reactions").with(csrf())
                        .param("customer", 顧客).param("reaction", "ふつう").param("memo", "少し甘い")
                        .param("requestId", UUID.randomUUID().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/proposals?customer=" + 顧客 + "&added=PR*"));

        同じ要求を二度送る(番号, 顧客);
        mockMvc.perform(get("/proposals").param("customer", 顧客))
                .andExpect(content().string(Matchers.containsString("少し甘い")))
                .andExpect(content().string(Matchers.containsString("追記 2 回")));
    }

    private void 同じ要求を二度送る(String 番号, String 顧客) throws Exception {
        String 同じ要求 = UUID.randomUUID().toString();
        for (int 回 = 0; 回 < 2; 回++) {
            mockMvc.perform(post("/proposals/" + 番号 + "/reactions").with(csrf())
                            .param("customer", 顧客).param("reaction", "ふつう").param("memo", "少し甘い")
                            .param("requestId", 同じ要求))
                    .andExpect(status().is3xxRedirection());
        }
    }

    @Test
    void 商品を選ばなければ断り_入力を残して直せる() throws Exception {
        String 顧客 = 顧客を登録する();

        mockMvc.perform(記録(顧客, "", "煮る", "ふつう"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(Matchers.containsString("提案する商品を 1 つ以上選んでください")))
                .andExpect(content().string(Matchers.containsString("顧客番号 " + 顧客)));
    }

    @Test
    void 自由入力の調理法は定型より優先する() throws Exception {
        String 顧客 = 顧客を登録する();
        String 商品 = 商品を登録する();

        mockMvc.perform(記録(顧客, 商品, "焼く", "ふつう").param("cookingMethodFree", "低温でゆっくり"))
                .andExpect(status().is3xxRedirection());

        assertThat(jdbc.queryForObject(
                "SELECT \"調理法\" FROM \"提案履歴データ\" WHERE \"顧客コード\" = ?", String.class, 顧客))
                .isEqualTo("低温でゆっくり");
    }

    @Test
    void 購入なしを選ぶと販売を付けない() throws Exception {
        String 顧客 = 顧客を登録する();
        String 商品 = 商品を登録する();

        mockMvc.perform(記録(顧客, 商品, "焼く", "ふつう").param("sale", "TS-20300401-0001").param("noPurchase", "true"))
                .andExpect(status().is3xxRedirection());

        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"提案履歴データ\" WHERE \"顧客コード\" = ? AND \"店頭販売番号\" IS NULL",
                Integer.class, 顧客)).isEqualTo(1);
    }

    @Test
    void 顧客の詳細に提案履歴が出る() throws Exception {
        String 顧客 = 顧客を登録する();
        String 商品 = 商品を登録する();
        mockMvc.perform(記録(顧客, 商品, "蒸す", "合わなかった")).andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/customers/" + 顧客))
                .andExpect(content().string(Matchers.containsString("蒸す")))
                .andExpect(content().string(Matchers.containsString("合わなかった")))
                .andExpect(content().string(Matchers.containsString("/proposals?customer=" + 顧客)));
    }

    private MockHttpServletRequestBuilder 記録(String 顧客, String 商品, String 調理法, String 反応) {
        return post("/proposals").with(csrf())
                .param("requestId", UUID.randomUUID().toString())
                .param("customer", 顧客)
                .param("productCodes", 商品)
                .param("productCodes", "")
                .param("cookingMethod", 調理法)
                .param("reaction", 反応);
    }

    private String 顧客の販売(String 顧客, String 商品) {
        String 販売 = 販売の仕込み.仕込む(jdbc, 商品, LocalDateTime.now(時計));
        jdbc.update("UPDATE \"店頭販売データ\" SET \"顧客コード\" = ?, \"顧客枝番\" = '00' WHERE \"店頭販売番号\" = ?", 顧客, 販売);
        return 販売;
    }

    private String 顧客を登録する() {
        return 顧客登録.登録する(
                new 顧客名("提案画面 花子"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8))))
                .顧客番号().値();
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("提案画面のテスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
