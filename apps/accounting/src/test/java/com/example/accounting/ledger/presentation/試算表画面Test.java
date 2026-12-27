package com.example.accounting.ledger.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 合計残高試算表の画面（S-06）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 試算表画面Test {

    private static final 操作者 経理 = new 操作者("keiri");

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    @Autowired
    private 下書きの保存 保存;

    @Autowired
    private 仕訳の確定 確定;

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 会計年度がなければ_先に作るように案内する() throws Exception {
        開く("/trial-balance").andExpect(status().isOk())
                .andExpect(content().string(containsString("会計年度がありません。")));
    }

    @Test
    void 科目ごとの残高と_合計の一致と_残っている下書きの件数を示す() throws Exception {
        準備.用意する();
        確定.確定する(下書き("1", 100_000), 1, new 確定要求ID("confirm-1"), 経理);
        下書き("2", 500);

        開く("/trial-balance?from=2027-04-01&to=2027-04-30").andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("売掛金"), containsString("110,000"), containsString("一致しています"),
                        containsString("下書きの仕訳が 1 件残っています。"),
                        containsString("期間 2027-04-01 ～ 2027-04-30"), containsString("印刷（PDF で保存）"),
                        containsString("<option value=\"2027-04-30\" selected=\"selected\">2027 年 4 月</option>"))));
    }

    @Test
    void 開始残高_借方_貸方_終了残高を_見出しの順に示す() throws Exception {
        準備.用意する();
        確定.確定する(下書き("1", 100_000), 1, new 確定要求ID("confirm-1"), 経理);
        確定.確定する(下書き("2", 仕訳の例.税込の売上("2027-05-10", 23_000)), 1, new 確定要求ID("confirm-2"), 経理);
        確定.確定する(下書き("3", 仕訳の例.仕訳("2027-05-11", 仕訳の例.行(1, 貸借区分.借方, "41110", 500, "10"),
                仕訳の例.行(2, 貸借区分.貸方, "11410", 500, "99"))), 1, new 確定要求ID("confirm-3"), 経理);

        assertThat(文字だけにする(開く("/trial-balance?from=2027-05-01&to=2027-05-31"))).contains(
                "開始残高 借方合計 貸方合計 終了残高", "11410 売掛金 借方 110,000 25,300 500 134,800",
                "41110 売上高 貸方 100,000 500 23,000 122,500", "合計 25,800 25,800 一致しています");
    }

    @Test
    void 期間を指定しなければ_会計期間から選んで示す() throws Exception {
        準備.用意する();

        開く("/trial-balance").andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("この期間に、動きも残高もありません。"), not(containsString("残っています。")))));
    }

    @Test
    void 月次の残高が壊れていれば_一致しないことを警告する() throws Exception {
        準備.用意する();
        確定.確定する(下書き("1", 100_000), 1, new 確定要求ID("confirm-1"), 経理);
        jdbcTemplate.update("UPDATE \"月次勘定科目残高\" SET \"借方金額\" = 1 WHERE \"勘定科目コード\" = '11410'");

        ResultActions 画面 = 開く("/trial-balance?from=2027-04-01&to=2027-04-30")
                .andExpect(content().string(allOf(containsString("role=\"alert\""),
                        containsString("借方と貸方が一致していません。"), not(containsString("一致しています")))));
        assertThat(文字だけにする(画面)).contains("合計 1 110,000 一致していません");
    }

    @ParameterizedTest
    @CsvSource({
            "2027-05-01,2027-04-30,終わりの月は、始まりの月以降にしてください。",
            "2027-04-01,'',期間は、一覧の月から選んでください。",
            "abc,2027-04-30,期間は、一覧の月から選んでください。"})
    void 選べない期間は_理由を示す(String 開始日, String 終了日, String 理由) throws Exception {
        準備.用意する();

        開く("/trial-balance?from=" + 開始日 + "&to=" + 終了日).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)));
    }

    private ResultActions 開く(String 宛先) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(宛先).with(user("keiri")));
    }

    private static String 文字だけにする(ResultActions 画面) throws Exception {
        return 画面.andReturn().getResponse().getContentAsString()
                .replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ");
    }

    private 仕訳ID 下書き(String 要求, long 税抜) {
        return 下書き(要求, 仕訳の例.税込の売上("2027-04-10", 税抜));
    }

    private 仕訳ID 下書き(String 要求, 仕訳の内容 内容) {
        return 保存.保存する(new 保存要求ID(要求), 内容, 経理).下書き().番号();
    }
}
