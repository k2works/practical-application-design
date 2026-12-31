package com.example.accounting.ledger.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.役割の見本;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.監査の読み取り;
import com.example.accounting.testsupport.記録の初期化;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 試算表と総勘定元帳の CSV 出力（US-14、US-15、NFR-S-23）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 帳簿の出力Test {

    private static final 操作者 経理 = new 操作者("keiri");

    private static final String 四月の試算表 = "/trial-balance.csv?from=2027-04-01&to=2027-04-30";

    private static final String 四月の元帳 = "/ledger.csv?account=11410&from=2027-04-01&to=2027-04-30";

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

    @BeforeEach
    void 用意する() {
        準備.用意する();
        役割の見本.足す(jdbcTemplate);
        int 番号 = 保存.保存する(new 保存要求ID(UUID.randomUUID().toString()),
                仕訳の例.税込の売上("2027-04-10", 100_000), 経理).下書き().番号().値();
        確定.確定する(new 仕訳ID(番号), 1, new 確定要求ID("csv-1"), 経理);
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
        役割の見本.消す(jdbcTemplate);
    }

    @Test
    void 試算表を_BOM付きのUTF8で_区切りのない金額にして出し_監査に残す() throws Exception {
        MockHttpServletResponse 応答 = 呼ぶ(四月の試算表, "keiri");

        assertThat(応答.getContentType()).isEqualTo("text/csv;charset=UTF-8");
        assertThat(応答.getHeader("Content-Disposition")).startsWith("attachment;").contains(".csv");
        assertThat(本文(応答)).startsWith("\uFEFF科目コード,勘定科目,残高の側,開始残高,借方合計,貸方合計,終了残高\r\n")
                .contains("\r\n11410,売掛金,借方,0,110000,0,110000\r\n")
                .endsWith("\r\n合計,,,,110000,110000,\r\n");
        assertThat(監査の読み取り.すべて(jdbcTemplate))
                .containsOnlyOnce("keiri/出力/成功/合計残高試算表/2027-04-01～2027-04-30");
    }

    @Test
    void 総勘定元帳を_開始残高と明細と合計にして出し_科目と絞り込みを監査に残す() throws Exception {
        assertThat(本文(呼ぶ(四月の元帳, "keiri")))
                .startsWith("\uFEFF日付,仕訳番号,摘要,訂正,相手科目,借方,貸方,残高\r\n,,開始残高,,,,,0\r\n2027-04-10,J-2027-000001,")
                .contains(",,諸口,110000,0,110000\r\n")
                .endsWith("\r\n,,合計,,,110000,0,110000\r\n");

        呼ぶ(四月の元帳 + "&partner=C-001&product=P-001", "keiri");
        assertThat(監査の読み取り.すべて(jdbcTemplate)).contains(
                "keiri/出力/成功/総勘定元帳/11410 2027-04-01～2027-04-30",
                "keiri/出力/成功/総勘定元帳/11410 2027-04-01～2027-04-30 取引先=C-001 製品=P-001");
    }

    @Test
    void 印刷の前に_試算表と元帳の指定を監査に残す() throws Exception {
        印刷を送る("/trial-balance/print?from=2027-04-01&to=2027-04-30").andExpect(status().isNoContent());
        印刷を送る("/ledger/print?account=11410&from=2027-04-01&to=2027-04-30&partner=&product=")
                .andExpect(status().isNoContent());

        assertThat(監査の読み取り.すべて(jdbcTemplate)).contains(
                "keiri/出力/成功/合計残高試算表/2027-04-01～2027-04-30",
                "keiri/出力/成功/総勘定元帳/11410 2027-04-01～2027-04-30");
    }

    @Test
    void 指定が誤っている印刷は_記録しない() throws Exception {
        印刷を送る("/trial-balance/print?from=2027-04-02&to=2027-04-30").andExpect(status().isUnprocessableContent());
        印刷を送る("/ledger/print?from=2027-04-01&to=2027-04-30").andExpect(status().isUnprocessableContent());

        assertThat(監査の読み取り.すべて(jdbcTemplate)).noneMatch(行 -> 行.contains("/出力/"));
    }

    @Test
    void 画面の印刷は_記録を残してから開く() throws Exception {
        assertThat(本文(呼ぶ("/trial-balance?from=2027-04-01&to=2027-04-30", "keiri")))
                .contains("data-url=\"/trial-balance/print\"", "/statement/print.js")
                .doesNotContain("window.print()");
        assertThat(本文(呼ぶ("/ledger?account=11410&from=2027-04-01&to=2027-04-30", "keiri")))
                .contains("data-url=\"/ledger/print\"", "data-account=\"11410\"", "/statement/print.js")
                .doesNotContain("window.print()");
    }

    private ResultActions 印刷を送る(String 住所) throws Exception {
        return 画面の呼び出し.用意する(context).perform(post(住所).with(user("keiri")).with(csrf()));
    }

    @ParameterizedTest
    @CsvSource({"keiri, 200", "sekinin, 200", "社長, 200", "税理士, 200", "企画・開発担当者, 403"})
    void 出力できる役割は_画面と同じ(String 利用者, int 状態) throws Exception {
        assertThat(呼ぶ(四月の試算表, 利用者).getStatus()).isEqualTo(状態);
        assertThat(呼ぶ(四月の元帳, 利用者).getStatus()).isEqualTo(状態);
    }

    @ParameterizedTest
    @CsvSource({"/trial-balance.csv?from=2027-04-02&to=2027-04-30", "/ledger.csv?account=99999",
        "/ledger.csv?from=2027-04-01&to=2027-04-30"})
    void 指定が誤っていれば_出力も記録もしない(String 住所) throws Exception {
        assertThat(呼ぶ(住所, "keiri").getStatus()).isEqualTo(422);
        assertThat(監査の読み取り.すべて(jdbcTemplate)).noneMatch(行 -> 行.contains("/出力/"));
    }

    @Test
    void 画面から_同じ指定の出力へたどれる() throws Exception {
        assertThat(本文(呼ぶ("/trial-balance?from=2027-04-01&to=2027-04-30", "keiri")))
                .contains("href=\"/trial-balance.csv?from=2027-04-01&amp;to=2027-04-30\"");
        assertThat(本文(呼ぶ("/ledger?account=11410&from=2027-04-01&to=2027-04-30", "keiri")))
                .contains("href=\"/ledger.csv?account=11410&amp;from=2027-04-01&amp;to=2027-04-30"
                        + "&amp;partner=&amp;product=\"");
    }

    private MockHttpServletResponse 呼ぶ(String 住所, String 利用者) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(住所).with(user(利用者))).andReturn().getResponse();
    }

    private static String 本文(MockHttpServletResponse 応答) throws Exception {
        return 応答.getContentAsString(StandardCharsets.UTF_8);
    }
}
