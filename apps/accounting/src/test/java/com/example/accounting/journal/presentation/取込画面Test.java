package com.example.accounting.journal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 取込の画面（S-04、US-13）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 取込画面Test {

    private static final String 見出し = "伝票番号,起票日,貸借,勘定科目コード,金額,税区分コード,取引先コード,製品コード,摘要\r\n";

    private final MockHttpSession session = new MockHttpSession();

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private 仕訳の準備 準備;

    @BeforeEach
    void 用意する() {
        準備.用意する();
        仕訳の例.内訳のマスタを用意する(jdbc);
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbc);
    }

    @Test
    void 確かめると_件数と合計金額を示し_まだ取り込まない() throws Exception {
        確かめる(正しい行()).andExpect(status().isOk()).andExpect(content().string(allOf(
                containsString("1 件"), containsString("110,000 円"), containsString("この内容で取り込む"))));

        assertThat(仕訳の件数()).isZero();
    }

    @Test
    void 誤りは_行の番号と理由を一覧にする() throws Exception {
        確かめる("S-1,2027-04-10,借方,99999,100,99,,,科目がない\r\n").andExpect(content().string(allOf(
                containsString("科目 99999 は登録されていません。"), containsString("1 件も取り込みません"))));
    }

    @Test
    void 読めないファイルは_理由を示す() throws Exception {
        確かめる("").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("取り込む行がありません。")));
    }

    @Test
    void 確かめたファイルを取り込み_一覧から取り消す() throws Exception {
        確かめる(正しい行());

        送る("/imports").andExpect(redirectedUrl("/imports"));

        assertThat(仕訳の件数()).isEqualTo(1);
        String 番号 = Objects.requireNonNull(jdbc.queryForObject("SELECT \"取込番号\" FROM \"取込データ\"", String.class));
        開く().andExpect(content().string(allOf(containsString(番号), containsString("売上.csv"),
                containsString("取り消す"))));

        画面の呼び出し.用意する(context).perform(get("/imports/" + 番号 + "/cancel").with(user("keiri")))
                .andExpect(content().string(allOf(containsString("下書き 1 件を削除します"), containsString("取り消しを実行する"))));
        assertThat(仕訳の件数()).isEqualTo(1);

        送る("/imports/" + 番号 + "/cancel").andExpect(redirectedUrl("/imports"));

        assertThat(仕訳の件数()).isZero();
        開く().andExpect(content().string(containsString("取消")));
    }

    @Test
    void 確かめないで取り込もうとすれば_理由を示す() throws Exception {
        送る("/imports").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("ファイルを選んで、内容を確かめてから取り込んでください。")));
    }

    @Test
    void ひな形は_見出しだけのCSV() throws Exception {
        byte[] 本文 = 画面の呼び出し.用意する(context).perform(get("/imports/template.csv").with(user("keiri")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();

        assertThat(new String(本文, StandardCharsets.UTF_8)).isEqualTo("\uFEFF" + 見出し);
    }

    private static String 正しい行() {
        return "S-1,2027-04-10,借方,11410,110000,99,C-001,,売上\r\nS-1,2027-04-10,貸方,41110,110000,10,,,\r\n";
    }

    private ResultActions 確かめる(String 行) throws Exception {
        MockMultipartFile ファイル = new MockMultipartFile("file", "売上.csv", "text/csv",
                (見出し + 行).getBytes(StandardCharsets.UTF_8));
        return 画面の呼び出し.用意する(context).perform(multipart("/imports/check").file(ファイル).param("kind", "売上")
                .session(session).with(user("keiri")).with(csrf()));
    }

    private ResultActions 送る(String 住所) throws Exception {
        return 画面の呼び出し.用意する(context).perform(post(住所).session(session).with(user("keiri")).with(csrf()));
    }

    private ResultActions 開く() throws Exception {
        return 画面の呼び出し.用意する(context).perform(get("/imports").with(user("keiri")));
    }

    private Integer 仕訳の件数() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM \"仕訳\"", Integer.class);
    }
}
