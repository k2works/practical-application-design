package com.example.salesmanagement.retail.presentation;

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
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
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

/** 後入力の画面（S-13）。紙の控えを過去の日時と紙の金額で入力する（US-47）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 販売の後入力画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private Clock 時計;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    @WithMockUser("staff")
    void 開くと入力の欄と売れる商品の選択肢が出る() throws Exception {
        String 商品 = 商品を登録する();

        mockMvc.perform(get("/retail-sales/backfill"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("紙の控えの入力")))
                .andExpect(content().string(Matchers.containsString("name=\"requestId\"")))
                .andExpect(content().string(Matchers.containsString("value=\"" + 商品 + "\"")));
    }

    @Test
    @WithMockUser("staff")
    void 控えを入力すると記録して完了の表示に戻る() throws Exception {
        String 商品 = 商品を登録する();
        String 控え = 新しい控え番号();

        mockMvc.perform(入力(UUID.randomUUID(), 控え, 商品, "1980", "1980"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/retail-sales/backfill?done=TS-*"));

        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"店頭販売データ\" WHERE \"外部伝票番号\" = ? AND \"後入力\" = TRUE",
                Integer.class, 控え)).isEqualTo(1);
    }

    @Test
    @WithMockUser("staff")
    void 開くと顧客番号の任意の欄が出る() throws Exception {
        mockMvc.perform(get("/retail-sales/backfill"))
                .andExpect(content().string(Matchers.containsString("name=\"customerNumber\"")))
                .andExpect(content().string(Matchers.containsString("顧客番号（任意")));
    }

    @Test
    @WithMockUser("staff")
    void 顧客番号を入れると販売に顧客が結びつく() throws Exception {
        String 商品 = 商品を登録する();
        String 控え = 新しい控え番号();
        String 顧客 = 顧客を登録する();

        mockMvc.perform(入力(UUID.randomUUID(), 控え, 商品, "1980", "").param("customerNumber", 顧客))
                .andExpect(status().is3xxRedirection());

        assertThat(jdbc.queryForObject(
                "SELECT \"顧客コード\" FROM \"店頭販売データ\" WHERE \"外部伝票番号\" = ?", String.class, 控え))
                .isEqualTo(顧客);
    }

    @Test
    @WithMockUser("staff")
    void 顧客番号が空なら顧客なしで記録する() throws Exception {
        String 商品 = 商品を登録する();
        String 控え = 新しい控え番号();

        mockMvc.perform(入力(UUID.randomUUID(), 控え, 商品, "1980", "").param("customerNumber", ""))
                .andExpect(status().is3xxRedirection());

        assertThat(jdbc.queryForObject(
                "SELECT \"顧客コード\" FROM \"店頭販売データ\" WHERE \"外部伝票番号\" = ?", String.class, 控え))
                .isNull();
    }

    @Test
    @WithMockUser("staff")
    void 顧客を確かめると氏名が出て_入力は残り_何も記録されない() throws Exception {
        String 顧客 = 顧客を登録する();
        String 控え = 新しい控え番号();
        int 販売の数 = 販売の数();

        mockMvc.perform(post("/retail-sales/backfill/customer-check").with(csrf())
                        .param("requestId", UUID.randomUUID().toString())
                        .param("receiptNumber", 控え)
                        .param("customerNumber", 顧客))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("後入力 太郎")))
                .andExpect(content().string(Matchers.containsString("value=\"" + 控え + "\"")))
                .andExpect(content().string(Matchers.containsString("value=\"" + 顧客 + "\"")));
        assertThat(販売の数()).isEqualTo(販売の数);
        assertThat(Objects.requireNonNull(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"備考\" LIKE '%後入力 太郎%'", Integer.class))).isZero();
    }

    @Test
    @WithMockUser("staff")
    void 登録のない顧客番号を確かめると見つからないと出る() throws Exception {
        mockMvc.perform(post("/retail-sales/backfill/customer-check").with(csrf())
                        .param("requestId", UUID.randomUUID().toString())
                        .param("customerNumber", "CST-NONE-0000"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("顧客が見つかりません")))
                .andExpect(content().string(Matchers.containsString("value=\"CST-NONE-0000\"")));
    }

    @Test
    @WithMockUser("staff")
    void 数量が数字でないまま確かめても画面に戻り_打った顧客番号と控え番号を残す() throws Exception {
        String 控え = 新しい控え番号();

        mockMvc.perform(post("/retail-sales/backfill/customer-check").with(csrf())
                        .param("requestId", UUID.randomUUID().toString())
                        .param("receiptNumber", 控え)
                        .param("customerNumber", "CST-NONE-0000")
                        .param("lines[0].quantity", "abc")
                        .param("paperTotal", "12x"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("顧客が見つかりません")))
                .andExpect(content().string(Matchers.containsString("value=\"" + 控え + "\"")))
                .andExpect(content().string(Matchers.containsString("value=\"CST-NONE-0000\"")));
    }

    @Test
    @WithMockUser("staff")
    void 顧客番号が空のまま確かめると番号を入れるよう案内する() throws Exception {
        mockMvc.perform(post("/retail-sales/backfill/customer-check").with(csrf())
                        .param("requestId", UUID.randomUUID().toString())
                        .param("customerNumber", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("顧客番号を入れてから確かめてください")));
    }

    @Test
    @WithMockUser("staff")
    void 登録のない顧客番号は断り_入力を残して直せる() throws Exception {
        String 商品 = 商品を登録する();

        mockMvc.perform(入力(UUID.randomUUID(), 新しい控え番号(), 商品, "1980", "").param("customerNumber", "CST-NONE-0000"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(Matchers.containsString("顧客が見つかりません")))
                .andExpect(content().string(Matchers.containsString("value=\"CST-NONE-0000\"")));
    }

    @Test
    @WithMockUser("staff")
    void 完了の表示は販売番号を示す() throws Exception {
        mockMvc.perform(get("/retail-sales/backfill").param("done", "TS-20300331-0001"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("TS-20300331-0001 を記録しました")));
    }

    @Test
    @WithMockUser("staff")
    void 同じ控え番号は断り_入力を残して直せる() throws Exception {
        String 商品 = 商品を登録する();
        String 控え = 新しい控え番号();
        mockMvc.perform(入力(UUID.randomUUID(), 控え, 商品, "1980", "")).andExpect(status().is3xxRedirection());

        mockMvc.perform(入力(UUID.randomUUID(), 控え, 商品, "1980", ""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(Matchers.containsString("この控え番号はすでに入力されています")))
                .andExpect(content().string(Matchers.containsString("value=\"" + 控え + "\"")));
    }

    @Test
    @WithMockUser("staff")
    void 控えの合計が違えば断る() throws Exception {
        String 商品 = 商品を登録する();

        mockMvc.perform(入力(UUID.randomUUID(), 新しい控え番号(), 商品, "1980", "2000"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(Matchers.containsString("控えの合計（2000 円）と明細の合計（1980 円）が一致しません")));
    }

    @Test
    @WithMockUser("staff")
    void 明細が空なら断る() throws Exception {
        mockMvc.perform(入力(UUID.randomUUID(), 新しい控え番号(), "", "", ""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(Matchers.containsString("商品を加えてください")));
    }

    @Test
    @WithMockUser("staff")
    void 七日より前は店舗スタッフには断られる() throws Exception {
        String 商品 = 商品を登録する();

        mockMvc.perform(明細を付ける(
                        入力する(UUID.randomUUID(), LocalDateTime.now(時計).minusDays(8), 新しい控え番号()), 商品, "1980", ""))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser("senmu")
    void 七日より前は専務なら入力できる() throws Exception {
        String 商品 = 商品を登録する();

        mockMvc.perform(明細を付ける(
                        入力する(UUID.randomUUID(), LocalDateTime.now(時計).minusDays(8), 新しい控え番号()), 商品, "1980", ""))
                .andExpect(status().is3xxRedirection());
    }

    private MockHttpServletRequestBuilder 入力(UUID 要求, String 控え, String 商品, String 紙の金額, String 控えの合計) {
        return 明細を付ける(入力する(要求, LocalDateTime.now(時計).minusDays(1), 控え), 商品, 紙の金額, 控えの合計);
    }

    private static MockHttpServletRequestBuilder 明細を付ける(
            MockHttpServletRequestBuilder 入力, String 商品, String 紙の金額, String 控えの合計) {
        return 入力.param("paperTotal", 控えの合計)
                .param("lines[0].productCode", 商品)
                .param("lines[0].quantity", 商品.isEmpty() ? "" : "1")
                .param("lines[0].paperAmount", 紙の金額)
                .param("lines[1].productCode", "")
                .param("lines[1].quantity", "")
                .param("lines[1].paperAmount", "");
    }

    private static MockHttpServletRequestBuilder 入力する(UUID 要求, LocalDateTime 日時, String 控え) {
        return post("/retail-sales/backfill").with(csrf())
                .param("requestId", 要求.toString())
                .param("saleDateTime", 日時.withSecond(0).withNano(0).toString())
                .param("receiptNumber", 控え);
    }

    private int 販売の数() {
        return Objects.requireNonNull(jdbc.queryForObject("SELECT COUNT(*) FROM \"店頭販売データ\"", Integer.class));
    }

    private static String 新しい控え番号() {
        return "R-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("後入力画面のテスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(1980))).商品コード().値();
    }

    private String 顧客を登録する() {
        return 顧客登録.登録する(
                new 顧客名("後入力 太郎"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8))))
                .顧客番号().値();
    }
}
