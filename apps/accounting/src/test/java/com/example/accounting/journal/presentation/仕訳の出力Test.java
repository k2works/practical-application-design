package com.example.accounting.journal.presentation;

import static com.example.accounting.testsupport.仕訳の例.内訳;
import static com.example.accounting.testsupport.仕訳の例.内訳付き;
import static com.example.accounting.testsupport.仕訳の例.税込の売上;
import static com.example.accounting.testsupport.仕訳の例.行;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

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
import com.example.accounting.testsupport.役割の見本;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.監査の読み取り;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;

/** 仕訳の検索結果の CSV 出力と、照会だけの役割の画面（US-12、NFR-S-23）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 仕訳の出力Test {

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

    @BeforeEach
    void 用意する() {
        準備.用意する();
        仕訳の例.内訳のマスタを用意する(jdbcTemplate);
        役割の見本.足す(jdbcTemplate);
    }

    @AfterEach
    void 記録を戻す() {
        役割の見本.消す(jdbcTemplate);
    }

    @Test
    void 明細を1行ずつ出し_画面と同じ名称にする() throws Exception {
        int 番号 = 下書き(仕訳の例.仕訳("2027-04-10",
                内訳付き(行(1, 貸借区分.借方, "11410", 300, "99"), 内訳("C-001", "")),
                内訳付き(行(2, 貸借区分.貸方, "41110", 300, "10"), 内訳("", "P-001"))));
        確定.確定する(new 仕訳ID(番号), 1, new 確定要求ID("export-1"), 経理);
        下書き(税込の売上("2027-04-20", 1_000));

        String 本文 = 本文(呼ぶ("/journals.csv?from=2027-04-01&to=2027-04-30", "keiri"));

        assertThat(本文)
                .startsWith("\uFEFF仕訳番号,起票日,摘要,区分,訂正,状態,貸借,勘定科目,金額,税区分,取引先,製品\r\n")
                .contains("\r\nJ-2027-000001,2027-04-10,見本の売上,通常,,確定,借方,11410 売掛金,300,")
                .contains(",C-001 ", "\r\nJ-2027-000001,2027-04-10,見本の売上,通常,,確定,貸方,41110 売上高,300,")
                .contains("\r\n,2027-04-20,見本の売上,通常,,下書き,借方,11410 売掛金,1100,");
        assertThat(本文.lines()).hasSize(6);
    }

    @Test
    void ページに関係なく_条件に合う全件を出し_条件を監査に残す() throws Exception {
        for (int 回 = 0; 回 < 51; 回++) {
            下書き(税込の売上("2027-04-10", 1_000));
        }

        assertThat(本文(呼ぶ("/journals.csv?status=下書き&from=&page=2", "税理士")).lines()).hasSize(1 + 51 * 3);
        assertThat(監査の読み取り.すべて(jdbcTemplate)).containsOnlyOnce("税理士/出力/成功/仕訳一覧/検索結果");
        assertThat(出力の条件()).isEqualTo("status=下書き");
    }

    @Test
    void 条件を指定しなければ_画面の初めの表示と同じ範囲を出す() throws Exception {
        下書き(税込の売上("2027-04-10", 1_000));

        呼ぶ("/journals.csv?page=1", "keiri");

        assertThat(出力の条件()).isEqualTo("指定なし（当月の仕訳と、すべての下書き）");
    }

    @ParameterizedTest
    @ValueSource(strings = {"社長", "税理士"})
    void 照会だけの役割には_直す操作を出さない(String 利用者) throws Exception {
        int 番号 = 下書き(税込の売上("2027-04-10", 1_000));

        assertThat(本文(呼ぶ("/journals", 利用者))).contains("見本の売上", "href=\"/journals.csv?page=1\"")
                .doesNotContain("新しい仕訳", "type=\"checkbox\"", "まとめて確定", "修正・削除", "/copy\"");
        assertThat(本文(呼ぶ("/journals/" + 番号, 利用者))).contains("見本の売上")
                .doesNotContain("修正・削除", "/copy\"");
    }

    @Test
    void 記帳できる役割には_直す操作を出す() throws Exception {
        int 番号 = 下書き(税込の売上("2027-04-10", 1_000));

        assertThat(本文(呼ぶ("/journals", "keiri")))
                .contains("新しい仕訳", "type=\"checkbox\"", "まとめて確定", "修正・削除", "/copy\"");
        assertThat(本文(呼ぶ("/journals/" + 番号, "keiri"))).contains("修正・削除", "/copy\"");
    }

    private String 出力の条件() {
        return jdbcTemplate.queryForObject(
                "SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"対象テーブル\" = '仕訳一覧'", String.class);
    }

    private int 下書き(仕訳の内容 内容) {
        return 保存.保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, 経理).下書き().番号().値();
    }

    private MockHttpServletResponse 呼ぶ(String 住所, String 利用者) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(住所).with(user(利用者))).andReturn().getResponse();
    }

    private static String 本文(MockHttpServletResponse 応答) throws Exception {
        return 応答.getContentAsString(StandardCharsets.UTF_8);
    }
}
