package com.example.accounting.ledger.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.application.仕訳の訂正;
import com.example.accounting.journal.application.訂正の指示;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.役割の見本;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;

/** 総勘定元帳の画面（S-05）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 総勘定元帳画面Test {

    private static final 操作者 経理 = new 操作者("keiri");

    private static final String 四月の売掛金 = "/ledger?account=11410&from=2027-04-01&to=2027-04-30";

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

    @Autowired
    private 仕訳の訂正 訂正;

    private int 番号;

    @BeforeEach
    void 用意する() {
        準備.用意する();
        役割の見本.足す(jdbcTemplate);
        番号 = 保存.保存する(new 保存要求ID(UUID.randomUUID().toString()),
                仕訳の例.税込の売上("2027-04-10", 100_000), 経理).下書き().番号().値();
        確定.確定する(new 仕訳ID(番号), 1, new 確定要求ID("ledger-1"), 経理);
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
        役割の見本.消す(jdbcTemplate);
    }

    @Test
    void 科目を選ばなければ_選ぶ欄だけを出す() throws Exception {
        assertThat(画面("/ledger", "keiri")).contains("11410 売掛金", "勘定科目を選んでください").doesNotContain("開始残高");
    }

    @Test
    void 明細と相手科目と残高を出し_仕訳の詳細へたどれる() throws Exception {
        assertThat(画面(四月の売掛金, "keiri")).contains(
                "開始残高", "2027-04-10", "J-2027-000001", "諸口", "110,000", "href=\"/journals/" + 番号 + "\"");
    }

    @Test
    void 訂正した仕訳は_訂正済と赤伝が分かる() throws Exception {
        訂正.訂正する(new 訂正の指示(new 仕訳ID(番号), new 訂正の日付(LocalDate.parse("2027-04-20")),
                new 訂正理由("金額の入力誤り"), new 訂正要求ID(UUID.randomUUID().toString()), Optional.empty()), 経理);

        assertThat(画面(四月の売掛金, "keiri")).contains("<td>訂正済</td>", "<td>赤伝</td>");
    }

    @Test
    void 照会だけの役割も_仕訳の詳細へたどれる() throws Exception {
        assertThat(画面(四月の売掛金, "税理士"))
                .contains("J-2027-000001", "href=\"/journals/" + 番号 + "\"");
    }

    @Test
    void 試算表の科目から_同じ期間の元帳へたどれる() throws Exception {
        assertThat(画面("/trial-balance?from=2027-04-01&to=2027-04-30", "keiri"))
                .contains("href=\"/ledger?account=11410&amp;from=2027-04-01&amp;to=2027-04-30\"");
    }

    /** 印刷した紙には選ぶ欄が出ないので、科目と期間を文で出す。 */
    @Test
    void 印刷する紙に_科目と期間が出る() throws Exception {
        assertThat(画面(四月の売掛金, "keiri"))
                .contains("勘定科目 11410 売掛金　期間 2027-04-01 ～ 2027-04-30", "印刷（PDF で保存）", "@media print");
    }

    private String 画面(String 住所, String 利用者) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(住所).with(user(利用者)))
                .andReturn().getResponse().getContentAsString();
    }
}
