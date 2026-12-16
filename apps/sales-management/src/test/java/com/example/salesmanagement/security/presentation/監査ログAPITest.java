package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 監査ログの照会 API（US-26）。期間・利用者・操作・対象で絞り込み、CSV で出力できる。照会そのものも監査に残る。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 監査ログAPITest {

    private static final String 日 = "2035-08-20";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 利用者と操作と対象で絞り込み_新しい順に返す() throws Exception {
        String 利用者 = 利用者を用意する();
        記録する(利用者, "閲覧", "CT-1", "9:00:00", null);
        記録する(利用者, "閲覧", "CT-2", "11:00:00", "備考あり");
        記録する(利用者, "登録", "CT-3", "10:00:00", null);

        絞り込む("user=" + 利用者).andExpect(status().isOk())
                .andExpect(jsonPath("$.truncated").value(false))
                .andExpect(jsonPath("$.items.length()").value(3))
                .andExpect(jsonPath("$.items[0].recordId").value("CT-2"))
                .andExpect(jsonPath("$.items[0].action").value("閲覧"))
                .andExpect(jsonPath("$.items[0].result").value("成功"))
                .andExpect(jsonPath("$.items[0].table").value("顧客マスタ"))
                .andExpect(jsonPath("$.items[0].loginId").value(利用者))
                .andExpect(jsonPath("$.items[0].occurredAt").value(日 + "T11:00:00"))
                .andExpect(jsonPath("$.items[0].remark").value("備考あり"))
                .andExpect(jsonPath("$.items[1].recordId").value("CT-3"));
        絞り込む("user=" + 利用者 + "&action=閲覧").andExpect(jsonPath("$.items.length()").value(2));
        絞り込む("user=" + 利用者 + "&recordId=CT-3").andExpect(jsonPath("$.items.length()").value(1));
        絞り込む("user=" + 利用者 + "&table=商品マスタ").andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test
    void 空欄の条件は指定なしとして扱う() throws Exception {
        String 利用者 = 利用者を用意する();
        記録する(利用者, "閲覧", "CT-1", "9:00:00", null);

        絞り込む("user=" + 利用者 + "&action=&table=&recordId=").andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void 照会そのものが閲覧として監査に残り_条件や個人情報は備考に書かない() throws Exception {
        String 利用者 = 利用者を用意する();
        int 前 = 照会の記録の数();

        絞り込む("user=" + 利用者).andExpect(status().isOk());

        assertThat(照会の記録の数()).isEqualTo(前 + 1);
        assertThat(jdbc.queryForObject("SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"ログインID\" = 'senmu'"
                + " AND \"テーブル名\" = '監査ログデータ' ORDER BY \"ID\" DESC LIMIT 1", String.class))
                .isEqualTo("監査ログを表示");
    }

    @Test
    void 条件が正しくなければ_422() throws Exception {
        mockMvc.perform(get("/api/v1/audit-logs").param("from", 日))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("期間の開始と終了を指定してください"));
        mockMvc.perform(get("/api/v1/audit-logs").param("from", "2035-08-21").param("to", 日))
                .andExpect(status().isUnprocessableContent());
        mockMvc.perform(get("/api/v1/audit-logs").param("from", "2035-08-20").param("to", "2036-08-20"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("期間は 366 日までにしてください"));
        mockMvc.perform(get("/api/v1/audit-logs").param("from", "あした").param("to", 日))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("日付は yyyy-MM-dd で指定してください"));
        絞り込む("action=ぜんぶ").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("操作の種類が正しくありません"));
    }

    @Test
    void CSVで出力でき_BOMと見出しと行があり_式として読まれる値は無害にする() throws Exception {
        String 利用者 = 利用者を用意する();
        記録する(利用者, "閲覧", "CT-1", "9:00:00", "=1+1");
        記録する(利用者, "登録", "CT-2", "10:00:00", "a,b");

        String csv = mockMvc.perform(get("/api/v1/audit-logs/export.csv")
                        .param("from", 日).param("to", 日).param("user", 利用者))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "text/csv;charset=UTF-8"))
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=\"audit_" + 日 + "_" + 日 + ".csv\""))
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);

        String[] 行 = csv.split("\r\n");
        assertThat(行[0]).isEqualTo("﻿日時,ログインID,操作,結果,対象の表,対象の行,備考");
        assertThat(行[1]).isEqualTo(日 + " 10:00:00," + 利用者 + ",登録,成功,顧客マスタ,CT-2,\"a,b\"");
        assertThat(行[2]).isEqualTo(日 + " 09:00:00," + 利用者 + ",閲覧,成功,顧客マスタ,CT-1,'=1+1");
    }

    @Test
    void CSVの出力も閲覧として監査に残る() throws Exception {
        int 前 = 照会の記録の数();

        mockMvc.perform(get("/api/v1/audit-logs/export.csv").param("from", 日).param("to", 日))
                .andExpect(status().isOk());

        assertThat(照会の記録の数()).isEqualTo(前 + 1);
        assertThat(jdbc.queryForObject("SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"ログインID\" = 'senmu'"
                + " AND \"テーブル名\" = '監査ログデータ' ORDER BY \"ID\" DESC LIMIT 1", String.class))
                .isEqualTo("監査ログを CSV で出力");
    }

    @Test
    void 上限を超える記録のCSVは_途中で切らずに断る() throws Exception {
        String 利用者 = 利用者を用意する();
        jdbc.batchUpdate("INSERT INTO \"監査ログデータ\" (\"ログインID\", \"操作\", \"結果\", \"テーブル名\", \"レコードID\","
                + " \"操作日時\", \"作成者\", \"更新者\") VALUES (?, CAST('閲覧' AS \"監査操作\"), '成功', '顧客マスタ', ?,"
                + " TIMESTAMP '2035-09-01 10:00:00', 't', 't')",
                java.util.stream.IntStream.range(0, 1001).mapToObj(i -> new Object[] {利用者, "BULK-" + i}).toList());

        mockMvc.perform(get("/api/v1/audit-logs/export.csv?from=2035-09-01&to=2035-09-01&user=" + 利用者))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("1000 件を超えています")));
        mockMvc.perform(get("/api/v1/audit-logs?from=2035-09-01&to=2035-09-01&user=" + 利用者))
                .andExpect(jsonPath("$.truncated").value(true))
                .andExpect(jsonPath("$.items.length()").value(1000));
    }

    private int 照会の記録の数() {
        return Objects.requireNonNull(jdbc.queryForObject("SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"ログインID\" = 'senmu'"
                + " AND \"テーブル名\" = '監査ログデータ'", Integer.class));
    }

    private ResultActions 絞り込む(String 条件) throws Exception {
        return mockMvc.perform(get("/api/v1/audit-logs?from=" + 日 + "&to=" + 日 + "&" + 条件));
    }

    private String 利用者を用意する() {
        return "al-" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    void 監査ログを開いた記録は既定で除き_含める指定で出す() throws Exception {
        String 利用者 = 利用者を用意する();
        記録する(利用者, "閲覧", "CT-1", "9:00:00", null);
        jdbc.update("INSERT INTO \"監査ログデータ\" (\"ログインID\", \"操作\", \"結果\", \"テーブル名\", \"レコードID\","
                + " \"操作日時\", \"作成者\", \"更新者\") VALUES (?, CAST('閲覧' AS \"監査操作\"), '成功', '監査ログデータ',"
                + " 'R', ?, 't', 't')", 利用者, LocalDateTime.parse(日 + "T10:00:00"));

        絞り込む("user=" + 利用者).andExpect(jsonPath("$.items.length()").value(1));
        絞り込む("user=" + 利用者 + "&includeAuditViews=true").andExpect(jsonPath("$.items.length()").value(2));
    }

    private void 記録する(String 利用者, String 操作, String 行, String 時刻, String 備考) {
        jdbc.update("INSERT INTO \"監査ログデータ\" (\"ログインID\", \"操作\", \"結果\", \"テーブル名\", \"レコードID\","
                + " \"操作日時\", \"備考\", \"作成者\", \"更新者\")"
                + " VALUES (?, CAST(? AS \"監査操作\"), '成功', '顧客マスタ', ?, ?, ?, 't', 't')",
                利用者, 操作, 行, LocalDateTime.parse(日 + "T" + (時刻.length() == 7 ? "0" + 時刻 : 時刻)), 備考);
    }
}
