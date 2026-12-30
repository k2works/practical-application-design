package com.example.accounting.journal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import com.jayway.jsonpath.JsonPath;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 仕訳の下書きを保存する API の形と、誤りの示し方（US-08）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 仕訳APITest {

    private static final String 借方の行 = 行("借方", "11410", "110000", "99");
    private static final String 貸方の行 = 行("貸方", "41110", "100000", "10");
    private static final String 消費税の行 = 行("貸方", "21510", "10000", "99");

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    @BeforeEach
    void 用意する() {
        準備.用意する();
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 保存すると_合計と差額と確定できない理由を返す() throws Exception {
        送る(仕訳(新しい要求(), "2027-04-10", 借方の行, 貸方の行))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("下書き"))
                .andExpect(jsonPath("$.debitTotal").value(110_000))
                .andExpect(jsonPath("$.creditTotal").value(100_000))
                .andExpect(jsonPath("$.difference").value(10_000))
                .andExpect(jsonPath("$.confirmable").value(false))
                .andExpect(jsonPath("$.reasons[0]").value("貸借が一致していません。借方が 10,000 円多くなっています。"));
    }

    @Test
    void 貸借が一致すれば_確定できると返す() throws Exception {
        送る(仕訳(新しい要求(), "2027-04-10", 借方の行, 貸方の行, 消費税の行))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.difference").value(0))
                .andExpect(jsonPath("$.confirmable").value(true))
                .andExpect(jsonPath("$.reasons").isEmpty());
    }

    @Test
    void 同じ要求の再送は200で同じ下書きを返し_内容が違えば409にする() throws Exception {
        String 要求 = 新しい要求();
        String 最初 = 送る(仕訳(要求, "2027-04-10", 借方の行)).andReturn().getResponse().getContentAsString();

        送る(仕訳(要求, "2027-04-10", 借方の行)).andExpect(status().isOk()).andExpect(content().json(最初));
        送る(仕訳(要求, "2027-04-11", 借方の行)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("REQUEST_ID_CONFLICT"));
        assertThat(仕訳の件数()).isEqualTo(1);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            借方 | 11410 | 0      | 99 | 1 行目：明細の金額は、1 円以上 99,999,999,999,999 円以下で入力してください。
            借方 | 11410 | -1     | 99 | 1 行目：明細の金額は、1 円以上 99,999,999,999,999 円以下で入力してください。
            借方 | 11410 | 1.5    | 99 | 1 行目：金額は円単位の整数で入力してください。
            借方 | 11410 | 1e-999999999 | 99 | 1 行目：金額は円単位の整数で入力してください。
            借方 | 11410 | 1e999999999  | 99 | 1 行目：金額は円単位の整数で入力してください。
            借方 | 11410 | null   | 99 | 1 行目：金額を、数字だけで入力してください（円単位の整数）。
            左   | 11410 | 1      | 99 | 1 行目：貸借を選んでください。
            借方 | ''    | 1      | 99 | 1 行目：勘定科目を選んでください。
            借方 | 11410 | 1      | '' | 1 行目：税区分を選んでください。
            借方 | 99999 | 1      | 99 | 1 行目：科目 99999 は登録されていません。
            """)
    void 明細の誤りは422で_行と理由を返す(String 側, String 科目, String 金額, String 税区分, String 理由) throws Exception {
        送る(仕訳(新しい要求(), "2027-04-10", 行(側, 科目, 金額, 税区分)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("LINE"))
                .andExpect(jsonPath("$.line").value(1))
                .andExpect(jsonPath("$.detail").value(理由));
        assertThat(仕訳の件数()).isZero();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            2027-03-31   | 2027-03-31 の会計期間がありません。起票日を直すか、会計年度を作成してください。
            ''           | 起票日を入力してください。
            2027-02-30   | 起票日を入力してください。
            +12027-04-10 | 起票日を入力してください。
            ２０２７-０４-１０ | 起票日を入力してください。
            """)
    void 起票日の誤りは422で_日付の誤りだと分かる(String 日付, String 理由) throws Exception {
        送る(仕訳(新しい要求(), 日付, 借方の行))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("ENTRY_DATE"))
                .andExpect(jsonPath("$.detail").value(理由));
    }

    @Test
    void 区分が決算整理の仕訳も保存できる() throws Exception {
        送る(仕訳(新しい要求(), "2027-04-30", 借方の行).replace("通常", "決算整理"))
                .andExpect(status().isCreated());

        assertThat(jdbcTemplate.queryForObject("SELECT CAST(\"仕訳区分\" AS VARCHAR) FROM \"仕訳\"", String.class))
                .isEqualTo("決算整理");
    }

    @Test
    void 摘要と明細と区分の誤りは422にする() throws Exception {
        String 正しい = 仕訳(新しい要求(), "2027-04-10", 借方の行);

        誤りになる(正しい.replace("見本の売上", " "), "摘要を入力してください。");
        誤りになる(仕訳(新しい要求(), "2027-04-10"), "明細を 1 行以上入力してください。");
        誤りになる(正しい.replace("通常", "年次"), "仕訳の区分は「通常」か「決算整理」を選んでください。");
        誤りになる("{}", "保存要求 ID は、半角の英数字とハイフンの 36 文字以内にしてください。");
    }

    @Test
    void 取引先と製品を指定して保存し_空の指定は_なしにする() throws Exception {
        仕訳の例.内訳のマスタを用意する(jdbcTemplate);

        送る(仕訳(新しい要求(), "2027-04-10",
                内訳の行("借方", "11410", "99", "C-001", ""), 内訳の行("貸方", "41110", "10", "", "P-001")))
                .andExpect(status().isCreated());

        assertThat(jdbcTemplate.queryForList("""
                SELECT CONCAT(COALESCE("取引先コード", 'なし'), '/', COALESCE("製品コード", 'なし'))
                FROM "仕訳貸借明細" ORDER BY "仕訳行番号\"""", String.class)).containsExactly("C-001/なし", "なし/P-001");
    }

    @Test
    void 使えない製品の明細は422で_行と理由を返す() throws Exception {
        送る(仕訳(新しい要求(), "2027-04-10", 内訳の行("貸方", "41110", "10", "", "P-999")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("LINE"))
                .andExpect(jsonPath("$.detail").value("1 行目：製品 P-999 は登録されていません。"));
    }

    private static String 内訳の行(String 側, String 科目, String 税区分, String 取引先, String 製品) {
        return ("{\"side\": \"%s\", \"accountCode\": \"%s\", \"amount\": 100, \"taxCode\": \"%s\","
                + " \"partnerCode\": \"%s\", \"productCode\": \"%s\"}").formatted(側, 科目, 税区分, 取引先, 製品);
    }

    @Test
    void 下書きを直すと200で合計を返し_古い版は409にする() throws Exception {
        int 番号 = 保存した番号();

        直す(番号, 仕訳(新しい要求(), "2027-04-11", 借方の行, 貸方の行, 消費税の行).replaceFirst("\\{", "{\"version\": 1,"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(番号))
                .andExpect(jsonPath("$.confirmable").value(true));
        直す(番号, 仕訳(新しい要求(), "2027-04-12", 借方の行).replaceFirst("\\{", "{\"version\": 1,"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("VERSION_CONFLICT"));
    }

    @Test
    void 下書きを削除すると204を返し_もう一度は404にする() throws Exception {
        int 番号 = 保存した番号();

        削除する(番号).andExpect(status().isNoContent());

        削除する(番号).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
        assertThat(仕訳の件数()).isZero();
    }

    private int 保存した番号() throws Exception {
        String 応答 = 送る(仕訳(新しい要求(), "2027-04-10", 借方の行)).andReturn().getResponse().getContentAsString();
        return JsonPath.read(応答, "$.id");
    }

    private ResultActions 直す(int 番号, String 内容) throws Exception {
        return 画面の呼び出し.用意する(context).perform(put("/api/v1/journals/" + 番号).with(user("keiri")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(内容));
    }

    private ResultActions 削除する(int 番号) throws Exception {
        return 画面の呼び出し.用意する(context).perform(
                delete("/api/v1/journals/" + 番号).param("version", "1").with(user("keiri")).with(csrf()));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            2027-04-10 | true  | ''
            2027-03-31 | false | 2027-03-31 の会計期間がありません。起票日を直すか、会計年度を作成してください。
            2027-05-10 | false | 2027-05-10 の会計期間は「締め済」です。記帳できる期間の日付を選んでください。
            ''         | false | 起票日を入力してください。
            """)
    void 起票日に記帳できるかを_保存の前に答える(String 日付, boolean 記帳できる, String 理由) throws Exception {
        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = '締め済' WHERE \"開始日\" = DATE '2027-05-01'");

        画面の呼び出し.用意する(context)
                .perform(get("/api/v1/journals/entry-date").param("date", 日付).with(user("keiri")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.open").value(記帳できる))
                .andExpect(jsonPath("$.reason").value(理由));
    }

    @Test
    void 明細が200行を超えれば422にする() throws Exception {
        誤りになる(仕訳(新しい要求(), "2027-04-10", Collections.nCopies(201, 借方の行).toArray(String[]::new)),
                "明細は 200 行以内にしてください。");
        assertThat(仕訳の件数()).isZero();
    }

    @Test
    void 大きすぎる要求は_読み切らずに400にする() throws Exception {
        送る(仕訳(新しい要求(), "2027-04-10", " ".repeat(300_000) + 借方の行)).andExpect(status().isBadRequest());
        assertThat(仕訳の件数()).isZero();
    }

    @Test
    void 読めない形は400にする() throws Exception {
        送る("{\"lines\": ").andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        送る(仕訳(新しい要求(), "2027-04-10", "null")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("1 行目：貸借を選んでください。"));
    }

    private void 誤りになる(String 内容, String 理由) throws Exception {
        送る(内容).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("BUSINESS_RULE"))
                .andExpect(jsonPath("$.detail").value(理由));
    }

    private ResultActions 送る(String 内容) throws Exception {
        return 画面の呼び出し.用意する(context).perform(post("/api/v1/journals").with(user("keiri")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(内容));
    }

    private Integer 仕訳の件数() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"仕訳\"", Integer.class);
    }

    private static String 新しい要求() {
        return UUID.randomUUID().toString();
    }

    private static String 仕訳(String 要求, String 日付, String... 行) {
        return """
                {"requestId": "%s", "entryDate": "%s", "type": "通常", "description": "見本の売上", "lines": [%s]}"""
                .formatted(要求, 日付, String.join(",", 行));
    }

    private static String 行(String 側, String 科目, String 金額, String 税区分) {
        return """
                {"side": "%s", "accountCode": "%s", "amount": %s, "taxCode": "%s"}""".formatted(側, 科目, 金額, 税区分);
    }
}
