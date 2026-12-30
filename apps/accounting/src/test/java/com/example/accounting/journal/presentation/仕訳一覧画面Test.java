package com.example.accounting.journal.presentation;

import static com.example.accounting.testsupport.仕訳の例.仕訳;
import static com.example.accounting.testsupport.仕訳の例.税込の売上;
import static com.example.accounting.testsupport.仕訳の例.行;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.監査の読み取り;
import com.example.accounting.testsupport.記録の初期化;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.context.WebApplicationContext;

/** 仕訳の一覧と、まとめての確定（US-10）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 仕訳一覧画面Test {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    @Autowired
    private 下書きの保存 保存;

    @BeforeEach
    void 用意する() {
        準備.用意する();
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 期間と状態で絞り_起票日の順に_差額のある下書きが分かる() throws Exception {
        下書き(税込の売上("2027-05-10", 2_000));
        下書き(仕訳("2027-04-20", 行(1, 貸借区分.借方, "11410", 300, "99")));
        下書き(税込の売上("2027-04-10", 1_000));

        assertThat(画面(get("/journals").param("from", "2027-04-01").param("to", "2027-04-30")))
                .contains("2027-04-10", "2027-04-20", "下書き（差額あり）", "1,100", "2 件")
                .doesNotContain("<td>2027-05-10</td>");
        assertThat(画面(get("/journals"))).containsSubsequence(
                "<td>2027-04-10</td>", "<td>2027-04-20</td>", "<td>2027-05-10</td>");
        assertThat(画面(get("/journals").param("status", "確定"))).contains("0 件");
    }

    @Test
    void 決算整理は_一覧と詳細とまとめて確定の確認で区分が分かる() throws Exception {
        下書き(税込の売上("2027-04-10", 1_000));
        int 整理 = 下書き(税込の売上("2027-04-30", 2_000).決算整理にする());

        assertThat(画面(get("/journals"))).containsOnlyOnce("<td>決算整理</td>").contains("<td>通常</td>");
        assertThat(画面(get("/journals/{id}", 整理))).contains("区分 決算整理");
        assertThat(画面(送る("/journals/confirm-check").param("id", "" + 整理))).contains("区分 決算整理");
    }

    @Test
    void 区分で絞れる() throws Exception {
        下書き(税込の売上("2027-04-10", 1_000));
        下書き(税込の売上("2027-04-30", 2_000).決算整理にする());

        assertThat(画面(get("/journals").param("category", "決算整理")))
                .contains("1 件", "<td>2027-04-30</td>").doesNotContain("<td>2027-04-10</td>");
    }

    @Test
    void 詳細の一覧へ戻るは_直前の検索条件を保つ() throws Exception {
        int 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        var session = new MockHttpSession();
        画面(get("/journals").param("status", "下書き").session(session));

        assertThat(画面(get("/journals/{id}", 番号).session(session)))
                .contains("href=\"/journals?status=%E4%B8%8B%E6%9B%B8%E3%81%8D&amp;page=1\"");
        assertThat(画面(get("/journals/{id}", 番号))).contains("<a href=\"/journals\">一覧へ戻る</a>");
    }

    @Test
    void 五十件ずつ出し_条件を保ったまま次のページへ進める() throws Exception {
        for (int 回 = 0; 回 < 51; 回++) {
            下書き(税込の売上("2027-04-10", 1_000));
        }

        assertThat(画面(get("/journals").param("status", "下書き")))
                .contains("51 件", "1 / 2 ページ", "次の 50 件", "status=%E4%B8%8B%E6%9B%B8%E3%81%8D&amp;")
                .doesNotContain("前の 50 件");
        assertThat(画面(get("/journals").param("status", "下書き").param("page", "2")))
                .contains("51 件", "2 / 2 ページ", "前の 50 件").doesNotContain("次の 50 件");
    }

    @Test
    void 確認してから確定し_失敗した仕訳は理由を示して下書きに残す() throws Exception {
        int 正しい = 下書き(税込の売上("2027-04-10", 1_000));
        int 不一致 = 下書き(仕訳("2027-04-20", 行(1, 貸借区分.借方, "11410", 300, "99")));

        assertThat(画面(送る("/journals/confirm-check").param("id", "" + 正しい, "" + 不一致)))
                .contains("2 件の下書きを確定します。", "確定した仕訳は、変更も削除もできません。", "name=\"requestId\"");
        assertThat(確定した件数()).isZero();

        List<String> 要求 = List.of(UUID.randomUUID().toString(), UUID.randomUUID().toString());
        for (int 回 = 0; 回 < 2; 回++) {
            assertThat(画面(送る("/journals/confirm").param("id", "" + 正しい, "" + 不一致).param("version", "1", "1")
                    .param("requestId", 要求.toArray(String[]::new))))
                    .contains("1 件を確定しました。", "J-2027-000001", "1 件は確定できませんでした。下書きに残っています。", "貸借が一致していません。");
        }
        assertThat(確定した件数()).isEqualTo(1);
        assertThat(監査の読み取り.すべて(jdbcTemplate)).filteredOn(行 -> 行.contains("/確定/")).hasSize(1);
    }

    /** 科目違いに気づかないまま、取り消せない確定をしないようにする。 */
    @Test
    void 確認の画面は明細を出し_確定できない件と_なくなった件を知らせる() throws Exception {
        int 正しい = 下書き(税込の売上("2027-04-10", 1_000));
        int 不一致 = 下書き(仕訳("2027-04-20", 行(1, 貸借区分.借方, "11410", 300, "99")));

        assertThat(画面(送る("/journals/confirm-check").param("id", "" + 正しい, "" + 不一致, "99999")))
                .contains("11410 売掛金", "41110 売上高", "21510 仮受消費税", "課税売上 10 %",
                        "このうち 1 件は差額があり、確定できずに下書きに残ります。",
                        "選んだうち 1 件は、すでに確定または削除されています。");
    }

    @Test
    void 確認の後に直された下書きは_理由を示して下書きに残し_ほかは確定する() throws Exception {
        int 直される = 下書き(税込の売上("2027-04-10", 1_000));
        int そのまま = 下書き(税込の売上("2027-04-11", 1_000));
        assertThat(画面(送る("/journals/confirm-check").param("id", "" + 直される, "" + そのまま)))
                .contains("name=\"version\" value=\"1\"");
        jdbcTemplate.update("UPDATE \"仕訳\" SET \"バージョン\" = 2 WHERE \"ID\" = ?", 直される);

        assertThat(画面(送る("/journals/confirm").param("id", "" + 直される, "" + そのまま).param("version", "1", "1")
                .param("requestId", UUID.randomUUID().toString(), UUID.randomUUID().toString())))
                .contains("1 件を確定しました。", "ほかの人が直しました。開き直して確かめてください。");
        assertThat(確定した件数()).isEqualTo(1);
    }

    /** 一覧の金額だけでは、どの科目に入った仕訳か分からない。 */
    @Test
    void 詳細は明細と_入力した人と_確定した人を出す() throws Exception {
        int 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        assertThat(画面(get("/journals"))).contains("href=\"/journals/" + 番号 + "\"");
        assertThat(画面(get("/journals/" + 番号)))
                .contains("下書き", "2027-04-10", "11410 売掛金", "1,100", "課税売上 10 %", "入力した人", "keiri")
                .doesNotContain("確定した人");

        画面(送る("/journals/confirm").param("id", "" + 番号).param("version", "1")
                .param("requestId", UUID.randomUUID().toString()));

        assertThat(画面(get("/journals/" + 番号))).contains("J-2027-000001", "確定した人", "確定した日時", "複製");
    }

    @Test
    void ない仕訳の詳細は_一覧で理由を示す() throws Exception {
        画面の呼び出し.用意する(context).perform(get("/journals/99999").with(user("keiri")))
                .andExpect(redirectedUrl("/journals"))
                .andExpect(flash().attribute("error", "仕訳が見つかりません。"));
    }

    @Test
    void 選ばずに確定しようとすれば_一覧で理由を示し_ない仕訳は理由を返す() throws Exception {
        assertThat(画面(送る("/journals/confirm-check"))).contains("確定する下書きを選んでください。");
        assertThat(画面(送る("/journals/confirm").param("id", "99999").param("version", "1")
                .param("requestId", UUID.randomUUID().toString()))).contains("仕訳が見つかりません。");
        assertThat(画面(送る("/journals/confirm").param("id", "99999").param("requestId", UUID.randomUUID().toString())))
                .contains("確定する内容が足りません。");
    }

    private MockHttpServletRequestBuilder 送る(String 住所) {
        return post(住所).with(csrf());
    }

    private String 画面(MockHttpServletRequestBuilder 要求) throws Exception {
        return 画面の呼び出し.用意する(context).perform(要求.with(user("keiri")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    @Test
    void 読めない検索条件は_黙って外さず_欄を示して何も出さない() throws Exception {
        下書き(税込の売上("2027-04-10", 1_000));

        String 画面 = 画面の呼び出し.用意する(context)
                .perform(get("/journals?from=2027-13-01&min=abc&status=未定").with(user("keiri")))
                .andExpect(status().isUnprocessableContent()).andReturn().getResponse().getContentAsString();

        assertThat(画面).contains("次の検索条件を読めません：起票日（始まり）、状態、金額（下限）。その欄を直して、もう一度検索してください。", "該当する仕訳はありません")
                .doesNotContain("1,100");
    }

    @Test
    void 読めない検索条件では_CSVを出さない() throws Exception {
        int 監査の件数 = 監査の件数を数える();

        画面の呼び出し.用意する(context).perform(get("/journals.csv?account=%27&to=abc").with(user("keiri")))
                .andExpect(status().isUnprocessableContent());

        assertThat(監査の件数を数える()).isEqualTo(監査の件数);
    }

    private int 監査の件数を数える() {
        return Objects.requireNonNull(
                jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"監査ログデータ\"", Integer.class));
    }

    private int 下書き(仕訳の内容 内容) {
        return 保存.保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, new 操作者("keiri")).下書き().番号().値();
    }

    private Integer 確定した件数() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"仕訳\" WHERE \"仕訳状態\" = '確定'", Integer.class);
    }
}
