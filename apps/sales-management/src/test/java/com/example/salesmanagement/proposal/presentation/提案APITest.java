package com.example.salesmanagement.proposal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 提案の記録と、反応の追記（US-16）。履歴は追記のみで、現在の反応は最後の追記。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class 提案APITest {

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
    void 提案を記録すると番号が付き_商品と最初の反応が残り_監査にも残る() throws Exception {
        String 顧客 = 顧客を登録する();
        String 商品 = 商品を登録する();

        String 番号 = 記録する(new 入力(UUID.randomUUID(), 顧客, 商品, "焼く", "喜んだ", "また買う", null))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.proposalNumber").value(org.hamcrest.Matchers.startsWith("PR")))
                .andReturn().getResponse().getContentAsString().replaceAll(".*\"proposalNumber\":\"([^\"]+)\".*", "$1");

        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"提案商品明細\" m JOIN \"提案履歴データ\" h ON h.\"ID\" = m.\"提案ID\""
                        + " WHERE h.\"提案番号\" = ?", Integer.class, 番号)).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                "SELECT r.\"反応\" || '/' || r.\"反応連番\" FROM \"提案反応データ\" r"
                        + " JOIN \"提案履歴データ\" h ON h.\"ID\" = r.\"提案ID\" WHERE h.\"提案番号\" = ?",
                String.class, 番号)).isEqualTo("喜んだ/1");
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"テーブル名\" = '提案履歴データ' AND \"レコードID\" = ?",
                Integer.class, 番号)).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                "SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = '提案履歴データ' AND \"レコードID\" = ?",
                String.class, 番号)).isEqualTo("提案を記録（顧客 " + 顧客 + "）");
    }

    @Test
    void 購入なしの提案は販売を持たない() throws Exception {
        String 顧客 = 顧客を登録する();

        String 商品 = 商品を登録する();

        記録する(new 入力(UUID.randomUUID(), 顧客, 商品, null, "未確認", null, null)).andExpect(status().isCreated());

        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"提案履歴データ\" WHERE \"顧客コード\" = ? AND \"店頭販売番号\" IS NULL",
                Integer.class, 顧客)).isEqualTo(1);
    }

    @Test
    void 顧客の販売を引き継いで記録できる() throws Exception {
        String 顧客 = 顧客を登録する();
        String 商品 = 商品を登録する();
        String 販売 = 顧客の販売(顧客, 商品);

        記録する(new 入力(UUID.randomUUID(), 顧客, 商品, "煮る", "ふつう", null, 販売)).andExpect(status().isCreated());

        assertThat(jdbc.queryForObject(
                "SELECT \"店頭販売番号\" FROM \"提案履歴データ\" WHERE \"顧客コード\" = ?", String.class, 顧客)).isEqualTo(販売);
    }

    @Test
    void 別の顧客の販売は引き継げない() throws Exception {
        String 商品 = 商品を登録する();
        String 他人の販売 = 顧客の販売(顧客を登録する(), 商品);
        String 自分 = 顧客を登録する();

        記録する(new 入力(UUID.randomUUID(), 自分, 商品, null, "ふつう", null, 他人の販売))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("その販売は、この顧客の販売ではありません"));
    }

    @Test
    void いない顧客と商品は断る() throws Exception {
        String 商品 = 商品を登録する();
        String 顧客 = 顧客を登録する();

        記録する(new 入力(UUID.randomUUID(), "CST999999", 商品, null, "ふつう", null, null))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("顧客が見つかりません"));
        記録する(new 入力(UUID.randomUUID(), 顧客, "PD999999", null, "ふつう", null, null))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("商品 PD999999 が見つかりません"));
    }

    @Test
    void 同じ要求の再送は同じ提案を返し_二重には記録しない() throws Exception {
        String 顧客 = 顧客を登録する();
        String 商品 = 商品を登録する();
        UUID 要求 = UUID.randomUUID();

        String 最初 = 記録する(new 入力(要求, 顧客, 商品, null, "ふつう", null, null)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String 再送 = 記録する(new 入力(要求, 顧客, 商品, null, "ふつう", null, null)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        assertThat(再送).isEqualTo(最初);
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"提案履歴データ\" WHERE \"顧客コード\" = ?", Integer.class, 顧客)).isEqualTo(1);
    }

    @Test
    void 反応を追記すると現在の反応が変わり_履歴は残る() throws Exception {
        String 顧客 = 顧客を登録する();
        String 番号 = 提案を作る(顧客, 商品を登録する());

        mockMvc.perform(post("/api/v1/proposals/" + 番号 + "/reactions").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"requestId\":\"" + UUID.randomUUID()
                                + "\",\"reaction\":\"合わなかった\",\"memo\":\"味が濃い\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/proposals").param("customer", 顧客))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].proposalNumber").value(番号))
                .andExpect(jsonPath("$[0].reaction").value("合わなかった"))
                .andExpect(jsonPath("$[0].memo").value("味が濃い"))
                .andExpect(jsonPath("$[0].reactionCount").value(2));
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"提案反応データ\" r JOIN \"提案履歴データ\" h ON h.\"ID\" = r.\"提案ID\""
                        + " WHERE h.\"提案番号\" = ?", Integer.class, 番号)).isEqualTo(2);
    }

    @Test
    void いない提案への追記は断る() throws Exception {
        mockMvc.perform(post("/api/v1/proposals/PR000000000/reactions").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"requestId\":\"" + UUID.randomUUID() + "\",\"reaction\":\"ふつう\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("提案が見つかりません"));
    }

    @Test
    void 追記要求IDがなければ断る() throws Exception {
        String 番号 = 提案を作る(顧客を登録する(), 商品を登録する());

        mockMvc.perform(post("/api/v1/proposals/" + 番号 + "/reactions").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reaction\":\"ふつう\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("追記要求 ID がありません"));
    }

    @Test
    void 同じ追記要求を二度送っても反応は1件だけ増える() throws Exception {
        String 顧客 = 顧客を登録する();
        String 番号 = 提案を作る(顧客, 商品を登録する());
        String 本文 = "{\"requestId\":\"" + UUID.randomUUID() + "\",\"reaction\":\"ふつう\"}";

        for (int 回 = 0; 回 < 2; 回++) {
            mockMvc.perform(post("/api/v1/proposals/" + 番号 + "/reactions").with(csrf())
                            .contentType(MediaType.APPLICATION_JSON).content(本文))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/v1/proposals").param("customer", 顧客))
                .andExpect(jsonPath("$[0].reactionCount").value(2));
    }

    @Test
    void 顧客の提案は新しい順に商品名つきで返る() throws Exception {
        String 顧客 = 顧客を登録する();
        String 商品1 = 商品を登録する();
        String 商品2 = 商品を登録する();
        提案を作る(顧客, 商品1);
        提案を作る(顧客, 商品2);

        mockMvc.perform(get("/api/v1/proposals").param("customer", 顧客))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].products[0].name").value(org.hamcrest.Matchers.startsWith("提案のテスト")))
                .andExpect(jsonPath("$[0].proposedAt").exists());
    }

    @Test
    void 提案履歴を開いたことは閲覧として監査に残り_備考に顧客の氏名は出ない() throws Exception {
        String 顧客 = 顧客を登録する();

        mockMvc.perform(get("/api/v1/proposals").param("customer", 顧客)).andExpect(status().isOk());

        assertThat(jdbc.queryForObject(
                "SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"操作\" = '閲覧' AND \"テーブル名\" = '提案履歴データ'"
                        + " AND \"レコードID\" = ?", String.class, 顧客)).isEqualTo("顧客の提案履歴を表示");
    }

    private String 提案を作る(String 顧客, String 商品) throws Exception {
        return 記録する(new 入力(UUID.randomUUID(), 顧客, 商品, "焼く", "喜んだ", null, null))
                .andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"proposalNumber\":\"([^\"]+)\".*", "$1");
    }

    /** 画面から送る提案。調理法・メモ・販売は、なければ null。 */
    private record 入力(UUID 要求, String 顧客, String 商品, String 調理法, String 反応, String メモ, String 販売) {
    }

    private ResultActions 記録する(入力 入力) throws Exception {
        return mockMvc.perform(post("/api/v1/proposals").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"requestId\":\"" + 入力.要求() + "\",\"customerNumber\":\"" + 入力.顧客() + "\","
                        + "\"productCodes\":[\"" + 入力.商品() + "\"],"
                        + (入力.調理法() == null ? "" : "\"cookingMethod\":\"" + 入力.調理法() + "\",")
                        + (入力.メモ() == null ? "" : "\"memo\":\"" + 入力.メモ() + "\",")
                        + (入力.販売() == null ? "" : "\"saleNumber\":\"" + 入力.販売() + "\",")
                        + "\"reaction\":\"" + 入力.反応() + "\"}"));
    }

    private String 顧客の販売(String 顧客, String 商品) {
        String 販売 = 販売の仕込み.仕込む(jdbc, 商品, LocalDateTime.now(時計));
        jdbc.update("UPDATE \"店頭販売データ\" SET \"顧客コード\" = ?, \"顧客枝番\" = '00' WHERE \"店頭販売番号\" = ?", 顧客, 販売);
        return 販売;
    }

    private String 顧客を登録する() {
        return 顧客登録.登録する(
                        new 顧客名("提案 花子"), new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8))))
                .顧客番号().値();
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("提案のテスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
