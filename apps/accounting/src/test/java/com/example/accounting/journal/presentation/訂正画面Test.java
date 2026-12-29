package com.example.accounting.journal.presentation;

import static com.example.accounting.testsupport.仕訳の例.税込の売上;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.役割の見本;
import com.example.accounting.testsupport.画面の呼び出し;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 仕訳の訂正の画面と API、経緯の参照（US-11・12）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 訂正画面Test {

    private static final String 黒伝の明細 = """
            [{"side":"借方","accountCode":"11410","amount":2200,"taxCode":"99"},
             {"side":"貸方","accountCode":"41110","amount":2000,"taxCode":"10"},
             {"side":"貸方","accountCode":"21510","amount":200,"taxCode":"99"}]""";

    /** 会計年度の前の日に固定する。実行する日で、訂正の日付の既定が変わらないようにする。 */
    @TestConfiguration
    static class 固定の時計 {

        @Bean
        @Primary
        Clock 固定した時計() {
            return Clock.fixed(Instant.parse("2027-03-01T00:00:00Z"), ZoneId.of("Asia/Tokyo"));
        }
    }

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
    }

    @AfterEach
    void 記録を戻す() {
        役割の見本.消す(jdbcTemplate);
    }

    @Test
    void 訂正の画面は_元の内容と_記帳できる日付を出す() throws Exception {
        int 元 = 確定した売上();

        assertThat(画面("/journals/" + 元 + "/correction", "keiri"))
                .contains("仕訳の訂正", "J-2027-000001", "元の仕訳（変更されません）", "11410 売掛金", "data-amount=\"1100\"",
                        "value=\"2027-04-01\"", "訂正の理由", "黒伝を作らず、赤伝（打ち消し）だけを行う", "訂正を確定する");
    }

    @Test
    void APIは赤伝と黒伝の番号を返し_再送にも同じ答えを返す() throws Exception {
        int 元 = 確定した売上();
        String 本文 = 訂正の本文(黒伝の明細);

        for (int 回 = 0; 回 < 2; 回++) {
            訂正を送る(元, 本文, "keiri")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.originalNumber").value("J-2027-000001"))
                    .andExpect(jsonPath("$.redNumber").value("J-2027-000002"))
                    .andExpect(jsonPath("$.blackNumber").value("J-2027-000003"));
        }
    }

    @Test
    void 理由がないと_確定せず理由を返す() throws Exception {
        int 元 = 確定した売上();

        訂正を送る(元, 訂正の本文("[]").replace("金額の誤り", " "), "keiri")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("訂正の理由を、200 文字以内で入力してください。"));
    }

    @Test
    void 詳細は経緯をたどれ_訂正できる仕訳にだけ訂正するを出す() throws Exception {
        int 元 = 確定した売上();
        assertThat(画面("/journals/" + 元, "keiri")).contains("href=\"/journals/" + 元 + "/correction\"", "訂正する");
        assertThat(画面("/journals/" + 元, "税理士")).doesNotContain("訂正する");

        訂正を送る(元, 訂正の本文(黒伝の明細), "keiri").andExpect(status().isOk());
        int 赤伝 = 仕訳ID("J-2027-000002");
        int 黒伝 = 仕訳ID("J-2027-000003");

        assertThat(画面("/journals/" + 元, "税理士"))
                .contains("訂正の経緯", "金額の誤り", "keiri",
                        "href=\"/journals/" + 赤伝 + "\"", "href=\"/journals/" + 黒伝 + "\"");
        assertThat(画面("/journals/" + 元, "keiri")).doesNotContain("/correction\"");
        assertThat(画面("/journals/" + 赤伝, "keiri")).contains("href=\"/journals/" + 元 + "\"")
                .doesNotContain("/correction\"");
        assertThat(画面("/journals/" + 黒伝, "keiri"))
                .contains("href=\"/journals/" + 元 + "\"", "href=\"/journals/" + 黒伝 + "/correction\"");
        assertThat(画面("/journals?from=2027-04-01&to=2027-04-30", "keiri")).contains(">訂正済<", ">赤伝<", ">黒伝<");

        for (int 訂正できない : new int[] {元, 赤伝}) {
            画面の呼び出し.用意する(context).perform(get("/journals/" + 訂正できない + "/correction").with(user("keiri")))
                    .andExpect(status().isConflict());
        }
    }

    private ResultActions 訂正を送る(int 元, String 本文, String 利用者) throws Exception {
        return 画面の呼び出し.用意する(context).perform(post("/api/v1/journals/" + 元 + "/correction")
                .with(user(利用者)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(本文));
    }

    private static String 訂正の本文(String 明細) {
        return """
                {"requestId":"%s","entryDate":"2027-04-20","reason":"金額の誤り","description":"売上","lines":%s}"""
                .formatted(UUID.randomUUID(), 明細);
    }

    private String 画面(String 住所, String 利用者) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(住所).with(user(利用者)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private int 仕訳ID(String 仕訳番号) {
        return jdbcTemplate.queryForList("SELECT \"ID\" FROM \"仕訳\" WHERE \"仕訳番号\" = ?", Integer.class, 仕訳番号)
                .getFirst();
    }

    private int 確定した売上() {
        操作者 経理 = new 操作者("keiri");
        仕訳ID 番号 = 保存.保存する(new 保存要求ID(UUID.randomUUID().toString()), 税込の売上("2027-04-10", 1_000), 経理)
                .下書き().番号();
        確定.確定する(番号, 1, new 確定要求ID(UUID.randomUUID().toString()), 経理);
        return 番号.値();
    }
}
