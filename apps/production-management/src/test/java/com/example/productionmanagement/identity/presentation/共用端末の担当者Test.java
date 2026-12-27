package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.確定したロットの用意;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** 共用端末では、ログインし直さずに、担当者だけを選んで登録する（US-39）。 */
@SpringBootTest
@AutoConfigureMockMvc
class 共用端末の担当者Test {

    private static final LocalDate 初日 = LocalDate.of(2039, 3, 7);

    /** DB は共有なので、テストごとに別の利用者、担当者、ロットを使う。担当者（WK-目印）はプレス加工課（200）にいる。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private final String ロット = "LT-" + 目印;
    private final String 担当者 = "WK-" + 目印;
    private final MockHttpSession 端末 = new MockHttpSession();

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 端末の利用者とロットを用意する() {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, 初日);
        jdbcTemplate.update("""
                INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "共用端末", "作成者", "更新者")
                VALUES (?, '共用の端末', '200', '!', TRUE, 'test', 'test')""", 目印);
    }

    @Test
    void ホームは_役割の仕事の画面へ移る() throws Exception {
        送る(get("/"), 共用("製造課")).andExpect(redirectedUrl("/work-instructions"));
        送る(get("/"), 共用("品質管理課")).andExpect(redirectedUrl("/inspections"));
    }

    @Tag("US-22-AC2")
    @Test
    void 同じ課の人をボタンで出し_ほかの課の人は分ける() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO "担当者マスタ" ("担当者コード", "担当者名", "部門コード", "作成者", "更新者")
                VALUES (?, '仕上の人', '210', 'test', 'test')""", 担当者 + "-B");

        String 本文 = 画面(実績の画面(1), 共用("製造課"));

        assertThat(本文).doesNotContain("<select").contains("<legend>担当者</legend>");
        assertThat(本文.indexOf("value=\"" + 担当者 + "\"")).isPositive().isLessThan(本文.indexOf("<details>"));
        assertThat(本文.indexOf("value=\"" + 担当者 + "-B\"")).isGreaterThan(本文.indexOf("<details>"));
        assertThat(画面(実績の画面(1), user("sato").roles("製造課"))).contains("<select").doesNotContain("type=\"radio\"");
    }

    @Test
    void 担当者を選ばなければ登録できず_登録した担当者は次の既定になる() throws Exception {
        assertThat(画面(実績の画面(1), 共用("製造課"))).doesNotContain("checked");
        実績を送る(1, "").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("担当者を選んでください")));

        実績を送る(1, 担当者).andExpect(status().is3xxRedirection());

        assertThat(jdbcTemplate.queryForObject("""
                SELECT "担当者コード" || ' ' || "作成者" FROM "工程実績データ" WHERE "作業指示番号" = ?""", String.class, ロット))
                .isEqualTo(担当者 + " " + 目印);
        assertThat(画面(実績の画面(2), 共用("製造課"))).contains(選んである(担当者));
    }

    @Test
    void 入れ直すときは_直前の担当者より_選んだ人を残す() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO "担当者マスタ" ("担当者コード", "担当者名", "部門コード", "作成者", "更新者")
                VALUES (?, '仕上の人', '210', 'test', 'test')""", 担当者 + "-B");
        実績を送る(1, 担当者);

        String 断られた画面 = mvc.perform(実績(2, 担当者 + "-B", "99").with(共用("製造課")).session(端末))
                .andExpect(status().isUnprocessableContent()).andReturn().getResponse().getContentAsString()
                .replaceAll("\\s+", " ");

        assertThat(断られた画面).contains(選んである(担当者 + "-B"), "<details open=\"open\">")
                .doesNotContain(選んである(担当者));
    }

    @Test
    void 個人のログインでは_担当者を覚えない() throws Exception {
        RequestPostProcessor 個人 = user("sato").roles("製造課");
        送る(実績(1, 担当者, "100"), 個人).andExpect(status().is3xxRedirection());

        assertThat(画面(実績の画面(2), 個人)).doesNotContain("selected");
        assertThat(画面(実績の画面(2), 共用("製造課"))).doesNotContain("checked");
    }

    @Test
    void 検査場の端末では_検査者を選ばなければ登録できず_次の既定になる() throws Exception {
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, ロット);
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, ロット + "-B", "指示済", 初日);
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, ロット + "-B");
        assertThat(画面(検査の画面(ロット), 共用("品質管理課"))).contains("<legend>検査者</legend>").doesNotContain("checked");

        検査を送る("").andExpect(status().isUnprocessableContent());
        検査を送る(担当者).andExpect(redirectedUrl("/inspections"));

        assertThat(画面(検査の画面(ロット + "-B"), 共用("品質管理課"))).contains(選んである(担当者));
    }

    @Tag("US-36-AC3")
    @Test
    void 検査場の端末は_検査と生産指示を行き来できる() throws Exception {
        assertThat(画面("/inspections", 共用("品質管理課"))).contains("href=\"/work-instructions\"");
        assertThat(画面("/work-instructions/" + 初日, 共用("品質管理課"))).contains("href=\"/inspections\"");
        assertThat(画面("/work-instructions/" + 初日, 共用("製造課"))).doesNotContain("href=\"/inspections\"");
    }

    private RequestPostProcessor 共用(String 役割) {
        return user(目印).authorities(AuthorityUtils.createAuthorityList("ROLE_" + 役割, "SHARED_TERMINAL"));
    }

    private String 選んである(String 人) {
        return "value=\"" + 人 + "\" checked=\"checked\"";
    }

    private String 実績の画面(int 工順) {
        return "/production-lots/" + ロット + "/results/" + 工順;
    }

    private static String 検査の画面(String 番号) {
        return "/production-lots/" + 番号 + "/inspection";
    }

    private ResultActions 実績を送る(int 工順, String 人) throws Exception {
        return 送る(実績(工順, 人, "100"), 共用("製造課"));
    }

    private MockHttpServletRequestBuilder 実績(int 工順, String 人, String 数) {
        return post(実績の画面(工順)).with(csrf()).param("request", UUID.randomUUID().toString())
                .param("quantity", 数).param("setup", 工順 == 1 ? "30" : "").param("worker", 人);
    }

    private ResultActions 検査を送る(String 人) throws Exception {
        return 送る(post(検査の画面(ロット)).with(csrf()).param("request", UUID.randomUUID().toString())
                .param("passed", "100").param("failed", "0").param("inspector", 人), 共用("品質管理課"));
    }

    private ResultActions 送る(MockHttpServletRequestBuilder 要求, RequestPostProcessor 利用者) throws Exception {
        return mvc.perform(要求.with(利用者).session(端末));
    }

    private String 画面(String 場所, RequestPostProcessor 利用者) throws Exception {
        return 送る(get(場所), 利用者).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()
                .replaceAll("\\s+", " ");
    }
}
