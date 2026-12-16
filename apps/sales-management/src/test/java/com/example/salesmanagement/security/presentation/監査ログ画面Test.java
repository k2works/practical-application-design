package com.example.salesmanagement.security.presentation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDate;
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

/** 監査ログの画面（S-12、US-26）。条件を省くと今日までの 7 日間を見せ、誤りは理由を示して入力を残す。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 監査ログ画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock 時計;

    @Test
    void 条件を省くと今日までの7日間を見せ_その中の記録を新しい順に並べる() throws Exception {
        LocalDate 今日 = LocalDate.now(時計);
        String 利用者 = 利用者を用意する();
        記録する(利用者, "閲覧", "CT-OLD", 今日.minusDays(7).atTime(10, 0));
        記録する(利用者, "閲覧", "CT-FIRST", 今日.minusDays(6).atTime(10, 0));
        記録する(利用者, "登録", "CT-LAST", 今日.atTime(9, 30, 5));

        String 画面 = mockMvc.perform(get("/audit-logs").param("user", 利用者))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("監査ログ")))
                .andExpect(content().string(Matchers.containsString(今日.minusDays(6).toString())))
                .andExpect(content().string(Matchers.containsString("CT-FIRST")))
                .andExpect(content().string(Matchers.containsString("CT-LAST")))
                .andExpect(content().string(Matchers.containsString(今日 + " 09:30:05")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("CT-OLD"))))
                .andReturn().getResponse().getContentAsString();

        org.assertj.core.api.Assertions.assertThat(画面.indexOf("CT-LAST")).isLessThan(画面.indexOf("CT-FIRST"));
    }

    @Test
    void 終了だけが空なら今日まで_開始だけが空なら終了の7日間を見せる() throws Exception {
        LocalDate 今日 = LocalDate.now(時計);
        String 利用者 = 利用者を用意する();
        記録する(利用者, "閲覧", "CT-D7", 今日.minusDays(7).atTime(10, 0));
        記録する(利用者, "閲覧", "CT-D2", 今日.minusDays(2).atTime(10, 0));
        記録する(利用者, "閲覧", "CT-D6", 今日.minusDays(6).atTime(10, 0));

        mockMvc.perform(get("/audit-logs").param("from", 今日.minusDays(3).toString()).param("to", "")
                        .param("user", 利用者))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("CT-D2")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("CT-D6"))))
                .andExpect(content().string(Matchers.containsString("value=\"" + 今日 + "\"")));
        mockMvc.perform(get("/audit-logs").param("from", "").param("to", 今日.toString()).param("user", 利用者))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("CT-D6")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("CT-D7"))))
                .andExpect(content().string(Matchers.containsString("value=\"" + 今日.minusDays(6) + "\"")));
    }

    @Test
    void 対象の表は期間にある表の名前から選べ_自分で打つこともできる() throws Exception {
        String 利用者 = 利用者を用意する();
        記録する(利用者, "閲覧", "CT-X", LocalDateTime.of(2036, 4, 4, 9, 0));

        mockMvc.perform(get("/audit-logs").param("from", "2036-04-04").param("to", "2036-04-04").param("user", 利用者))
                .andExpect(content().string(Matchers.containsString("<datalist")))
                .andExpect(content().string(Matchers.containsString("<option value=\"顧客マスタ\"")));
    }

    @Test
    void 監査ログを開いた記録は既定で出ず_含めるを選ぶと出る() throws Exception {
        String 利用者 = 利用者を用意する();
        jdbc.update("INSERT INTO \"監査ログデータ\" (\"ログインID\", \"操作\", \"結果\", \"テーブル名\", \"レコードID\","
                + " \"操作日時\", \"作成者\", \"更新者\") VALUES (?, CAST('閲覧' AS \"監査操作\"), '成功', '監査ログデータ',"
                + " 'SEEN-AUDIT', ?, 't', 't')", 利用者, LocalDateTime.of(2036, 5, 5, 9, 0));

        mockMvc.perform(get("/audit-logs").param("from", "2036-05-05").param("to", "2036-05-05").param("user", 利用者))
                .andExpect(content().string(Matchers.not(Matchers.containsString("SEEN-AUDIT"))));
        mockMvc.perform(get("/audit-logs").param("from", "2036-05-05").param("to", "2036-05-05").param("user", 利用者)
                        .param("includeAuditViews", "true"))
                .andExpect(content().string(Matchers.containsString("SEEN-AUDIT")));
    }

    @Test
    void 利用者と操作と対象で絞り込める() throws Exception {
        String 利用者 = 利用者を用意する();
        記録する(利用者, "閲覧", "CT-A", LocalDateTime.of(2036, 3, 3, 9, 0));
        記録する(利用者, "登録", "CT-B", LocalDateTime.of(2036, 3, 3, 10, 0));

        mockMvc.perform(get("/audit-logs").param("from", "2036-03-03").param("to", "2036-03-03")
                        .param("user", 利用者).param("action", "登録"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("CT-B")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("CT-A"))));
        mockMvc.perform(get("/audit-logs").param("from", "2036-03-03").param("to", "2036-03-03")
                        .param("user", 利用者).param("table", "顧客マスタ").param("recordId", "CT-A"))
                .andExpect(content().string(Matchers.containsString("CT-A")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("CT-B"))));
    }

    @Test
    void 上限を超えたときは注意を出し_CSVのリンクは残す() throws Exception {
        String 利用者 = 利用者を用意する();
        jdbc.batchUpdate("INSERT INTO \"監査ログデータ\" (\"ログインID\", \"操作\", \"結果\", \"テーブル名\", \"レコードID\","
                + " \"操作日時\", \"作成者\", \"更新者\") VALUES (?, CAST('閲覧' AS \"監査操作\"), '成功', '顧客マスタ', ?,"
                + " TIMESTAMP '2036-06-01 10:00:00', 't', 't')",
                java.util.stream.IntStream.range(0, 1001).mapToObj(i -> new Object[] {利用者, "BULK-" + i}).toList());

        mockMvc.perform(get("/audit-logs").param("from", "2036-06-01").param("to", "2036-06-01").param("user", 利用者))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("1000 件を超えています")));
    }

    @Test
    void 上限ちょうどなら注意を出さない() throws Exception {
        String 利用者 = 利用者を用意する();
        jdbc.batchUpdate("INSERT INTO \"監査ログデータ\" (\"ログインID\", \"操作\", \"結果\", \"テーブル名\", \"レコードID\","
                + " \"操作日時\", \"作成者\", \"更新者\") VALUES (?, CAST('閲覧' AS \"監査操作\"), '成功', '顧客マスタ', ?,"
                + " TIMESTAMP '2036-06-02 10:00:00', 't', 't')",
                java.util.stream.IntStream.range(0, 1000).mapToObj(i -> new Object[] {利用者, "EXACT-" + i}).toList());

        mockMvc.perform(get("/audit-logs").param("from", "2036-06-02").param("to", "2036-06-02").param("user", 利用者))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("件を超えています"))));
    }

    @Test
    void 該当する記録がなければその旨を示す() throws Exception {
        mockMvc.perform(get("/audit-logs").param("from", "2036-04-03").param("to", "2036-04-03")
                        .param("user", "いない利用者"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("該当する記録はありません")));
    }

    @Test
    void 画面のフォームは空欄を空の文字で送る_空欄は指定なしとして扱う() throws Exception {
        mockMvc.perform(get("/audit-logs").param("from", "2036-04-03").param("to", "2036-04-03")
                        .param("user", "").param("action", "").param("table", "").param("recordId", ""))
                .andExpect(status().isOk());
    }

    @Test
    void 条件が正しくなければ理由を示し_入力した値を残す() throws Exception {
        mockMvc.perform(get("/audit-logs").param("from", "2036-04-05").param("to", "2036-04-03")
                        .param("user", "keep-user"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(Matchers.containsString("期間の開始は終了以前にしてください")))
                .andExpect(content().string(Matchers.containsString("value=\"2036-04-05\"")))
                .andExpect(content().string(Matchers.containsString("value=\"keep-user\"")));
    }

    @Test
    void CSVのリンクは今の条件を引き継ぐ() throws Exception {
        mockMvc.perform(get("/audit-logs").param("from", "2036-04-03").param("to", "2036-04-04").param("user", "u1"))
                .andExpect(content().string(Matchers.containsString("/api/v1/audit-logs/export.csv?")))
                .andExpect(content().string(Matchers.containsString("from=2036-04-03")))
                .andExpect(content().string(Matchers.containsString("user=u1")));
    }

    private String 利用者を用意する() {
        return "ui-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private void 記録する(String 利用者, String 操作, String 行, LocalDateTime 日時) {
        jdbc.update("INSERT INTO \"監査ログデータ\" (\"ログインID\", \"操作\", \"結果\", \"テーブル名\", \"レコードID\","
                + " \"操作日時\", \"作成者\", \"更新者\")"
                + " VALUES (?, CAST(? AS \"監査操作\"), '成功', '顧客マスタ', ?, ?, 't', 't')", 利用者, 操作, 行, 日時);
    }
}
