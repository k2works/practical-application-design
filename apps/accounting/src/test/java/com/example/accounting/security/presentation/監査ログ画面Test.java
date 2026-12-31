package com.example.accounting.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.testsupport.役割の見本;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.監査の読み取り;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Objects;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 監査ログの画面（S-15、US-27）。 */
@SpringBootTest
@ActiveProfiles("dev")
class 監査ログ画面Test {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void 記録を用意する() {
        役割の見本.足す(jdbcTemplate);
        jdbcTemplate.update("DELETE FROM \"監査ログデータ\"");
        残す("2027-04-01T09:00:00", new 記録("keiri", "登録", "勘定科目マスタ", "11410", null));
        残す("2027-04-02T23:59:59", new 記録("sekinin", "権限変更", "利用者マスタ", "keiri", null));
        残す("2027-04-03T00:00:00", new 記録("keiri", "確定", "仕訳", "J-2027-000001", "確定の備考"));
    }

    @AfterEach
    void 記録を戻す() {
        役割の見本.消す(jdbcTemplate);
    }

    @Test
    void 新しい順に並べる() throws Exception {
        開く("/audit-logs", "sekinin").andExpect(status().isOk()).andExpect(content().string(
                org.hamcrest.Matchers.matchesPattern("(?s).*J-2027-000001.*利用者マスタ.*11410.*")));
    }

    @Test
    void 期間は_最後の日の終わりまでを含める() throws Exception {
        開く("/audit-logs?from=2027-04-02&to=2027-04-02", "sekinin").andExpect(content().string(allOf(
                containsString("利用者マスタ"), not(containsString("11410")), not(containsString("J-2027-000001")))));
    }

    @Test
    void 利用者と操作と対象で絞り込む() throws Exception {
        開く("/audit-logs?user=keiri&operation=確定", "sekinin").andExpect(content().string(allOf(
                containsString("J-2027-000001"), not(containsString("11410")), not(containsString("利用者マスタ")))));
        開く("/audit-logs?target=2027-0000", "sekinin").andExpect(content().string(allOf(
                containsString("J-2027-000001"), not(containsString("11410")))));
        開く("/audit-logs?target=勘定科目マスタ", "sekinin").andExpect(content().string(allOf(
                containsString("11410"), not(containsString("J-2027-000001")))));
    }

    @Test
    void 記録を選ぶと_変更の前後を示す() throws Exception {
        jdbcTemplate.update("INSERT INTO \"変更ログ\" (\"テーブル名\", \"レコードキー\", \"操作種別\", \"操作前データ\","
                + " \"操作後データ\", \"操作日時\", \"操作者\", \"作成者\", \"更新者\") VALUES ('勘定科目マスタ', '11410', 'UPDATE',"
                + " JSON_OBJECT('勘定科目名' VALUE '売掛金'), JSON_OBJECT('勘定科目名' VALUE '売掛金（国内）'),"
                + " CURRENT_TIMESTAMP, 'keiri', 'keiri', 'keiri')");
        jdbcTemplate.update("UPDATE \"監査ログデータ\" SET \"変更ログID\" = (SELECT MAX(\"ログID\") FROM \"変更ログ\")"
                + " WHERE \"対象キー\" = '11410'");

        開く("/audit-logs/" + 番号("11410"), "sekinin").andExpect(status().isOk()).andExpect(content().string(allOf(
                containsString("勘定科目名"), containsString("売掛金（国内）"))));
    }

    @Test
    void 五十件を超える分は_次のページに示す() throws Exception {
        for (int i = 0; i < 48; i++) {
            残す("2027-05-01T00:00:00", new 記録("keiri", "登録", "製品マスタ", "P" + i, null));
        }

        開く("/audit-logs", "sekinin").andExpect(content().string(allOf(
                containsString("次のページ"), not(containsString("11410")))));
        開く("/audit-logs?page=2", "sekinin").andExpect(content().string(allOf(
                containsString("11410"), containsString("前のページ"))));
    }

    @Test
    void ない記録は_見つからない() throws Exception {
        開く("/audit-logs/999999", "sekinin").andExpect(status().isNotFound());
    }

    @Test
    void 開いたことも監査に残す() throws Exception {
        開く("/audit-logs", "社長");
        開く("/audit-logs/" + 番号("11410"), "社長");

        assertThat(監査の読み取り.すべて(jdbcTemplate)).contains("社長/照会/成功/監査ログ/一覧",
                "社長/照会/成功/監査ログ/" + 番号("11410"));
    }

    @Test
    void CSVは_条件に合う記録を出し_出力を残す() throws Exception {
        String 本文 = 開く("/audit-logs.csv?user=keiri", "sekinin").andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(本文).contains("操作日時,利用者 ID,操作,結果,対象,対象の番号,備考,変更前,変更後",
                "J-2027-000001", "確定の備考").doesNotContain("権限変更");
        assertThat(監査の読み取り.すべて(jdbcTemplate)).contains("sekinin/出力/成功/監査ログ/一覧");
    }

    @Test
    void 社長には_CSVの出力を示さない() throws Exception {
        開く("/audit-logs", "社長").andExpect(content().string(not(containsString("CSV 出力"))));
        開く("/audit-logs", "sekinin").andExpect(content().string(containsString("CSV 出力")));
    }

    @Test
    void 読めない期間は_理由を示して断る() throws Exception {
        開く("/audit-logs?from=abc", "sekinin").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("期間は、日付で指定してください。")));
    }

    private record 記録(String ログインID, String 操作, String 表, String キー, String 備考) {
    }

    private void 残す(String 日時, 記録 内容) {
        jdbcTemplate.update("INSERT INTO \"監査ログデータ\" (\"ログインID\", \"操作\", \"結果\", \"対象テーブル\", \"対象キー\","
                + " \"操作日時\", \"備考\", \"作成者\", \"更新者\") VALUES (?, CAST(? AS \"監査操作\"), '成功', ?, ?, ?, ?, ?, ?)",
                内容.ログインID(), 内容.操作(), 内容.表(), 内容.キー(), LocalDateTime.parse(日時), 内容.備考(),
                内容.ログインID(), 内容.ログインID());
    }

    private int 番号(String キー) {
        return Objects.requireNonNull(jdbcTemplate.queryForObject(
                "SELECT MIN(\"ID\") FROM \"監査ログデータ\" WHERE \"対象キー\" = ?", Integer.class, キー));
    }

    private ResultActions 開く(String 住所, String 利用者) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(住所).with(user(利用者)));
    }
}
