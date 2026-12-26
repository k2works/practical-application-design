package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 渡されたパスワードは最初の 1 回だけ使え、本人が設定するまでほかの画面を開けない（NFR-S-03）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class パスワードの設定Test {

    private static final String 利用者 = "first-login";
    private static final String 渡された値 = "handed-over-once";
    private static final String 新しい値 = "my-own-long-secret";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder encoder;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void パスワードを渡された利用者を用意する() {
        jdbcTemplate.update("""
                INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "作成者", "更新者")
                VALUES (?, '初回の利用者', '100', ?, 'test', 'test')
                ON CONFLICT ("ログインID") DO UPDATE SET "パスワードハッシュ" = EXCLUDED."パスワードハッシュ",
                    "仮パスワード" = TRUE, "連続失敗回数" = 0, "ロック日時" = NULL""",
                利用者, encoder.encode(渡された値));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/orders/new", "/stocks", "/orders/unknown"})
    void 設定するまでは_どの画面を開いてもパスワードの画面へ移る(String 画面) throws Exception {
        MockHttpSession 端末 = ログインする(渡された値);

        mvc.perform(get(画面).session(端末)).andExpect(redirectedUrl("/password"));
    }

    @Test
    void 設定するまでは_登録も_APIも使えない() throws Exception {
        MockHttpSession 端末 = ログインする(渡された値);

        mvc.perform(post("/orders").with(csrf()).session(端末)).andExpect(redirectedUrl("/password"));
        mvc.perform(get("/api/v1/orders").session(端末)).andExpect(status().isForbidden());
    }

    @Test
    void 設定するとログアウトし_新しいパスワードだけで入れる(CapturedOutput 出力) throws Exception {
        MockHttpSession 端末 = ログインする(渡された値);
        mvc.perform(get("/password").session(端末)).andExpect(content().string(containsString("最初に、自分のパスワードを")));

        設定する(端末, 渡された値, 新しい値, 新しい値).andExpect(redirectedUrl("/login?changed"));

        assertThat(端末.isInvalid()).isTrue();
        mvc.perform(get("/login?changed")).andExpect(content().string(containsString("パスワードを設定しました")));
        mvc.perform(formLogin().user(利用者).password(渡された値)).andExpect(unauthenticated());
        mvc.perform(get("/").session(ログインする(新しい値))).andExpect(status().isOk());
        assertThat(出力).doesNotContain(渡された値, 新しい値);
        assertThat(変更の記録()).isEqualTo("パスワードを設定");
        assertThat(履歴()).contains("仮パスワード").doesNotContain("bcrypt", 新しい値);
    }

    @ParameterizedTest
    @CsvSource({
        "handed-over-once, my-own-long-secret, my-own-long-secret2, 新しいパスワードが、確認の欄と一致しません",
        "handed-over-once, handed-over-once,   handed-over-once,    いまと違うパスワードにしてください",
        "handed-over-once, short,              short,               パスワードは 8 文字以上にしてください",
        "handed-over-once, first-login,        first-login,         ログイン ID と同じパスワードは使えません",
        "wrong,            my-own-long-secret, my-own-long-secret,  いまのパスワードが違います"
    })
    void 使えない値は理由を示して断り_値は画面に戻さない(String 現在, String 新, String 確認, String 理由) throws Exception {
        MockHttpSession 端末 = ログインする(渡された値);

        設定する(端末, 現在, 新, 確認)
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)));

        mvc.perform(get("/").session(端末)).andExpect(redirectedUrl("/password"));
    }

    @Test
    void いまのパスワードを続けて間違えるとロックし_正しい値でも変えられない() throws Exception {
        MockHttpSession 端末 = ログインする(渡された値);
        for (int i = 0; i < 5; i++) {
            設定する(端末, "wrong", 新しい値, 新しい値).andExpect(status().isUnprocessableContent());
        }

        設定する(端末, 渡された値, 新しい値, 新しい値)
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("しばらくしてから")));
        mvc.perform(formLogin().user(利用者).password(渡された値)).andExpect(unauthenticated());
    }

    @Test
    void 設定を終えた利用者も_ホームから開いて変えられる() throws Exception {
        mvc.perform(get("/").with(user("admin"))).andExpect(content().string(containsString("href=\"/password\"")));
        mvc.perform(get("/password").with(user("admin"))).andExpect(status().isOk());
    }

    private MockHttpSession ログインする(String password) throws Exception {
        return (MockHttpSession) mvc.perform(formLogin().user(利用者).password(password))
                .andExpect(authenticated().withUsername(利用者))
                .andReturn().getRequest().getSession();
    }

    private ResultActions 設定する(MockHttpSession 端末, String 現在, String 新, String 確認) throws Exception {
        return mvc.perform(post("/password").with(csrf()).session(端末)
                .param("current", 現在).param("next", 新).param("confirm", 確認));
    }

    private String 変更の記録() {
        return jdbcTemplate.queryForObject("""
                SELECT "備考" FROM "監査ログデータ" WHERE "ログインID" = ? AND "操作" = '更新' AND "結果" = '成功'
                ORDER BY "ID" DESC LIMIT 1""", String.class, 利用者);
    }

    private String 履歴() {
        return jdbcTemplate.queryForObject("""
                SELECT string_agg("変更後データ"::text, ' ') FROM "変更履歴データ"
                WHERE "テーブル名" = '利用者マスタ' AND "レコードID" = ?""", String.class, 利用者);
    }
}
