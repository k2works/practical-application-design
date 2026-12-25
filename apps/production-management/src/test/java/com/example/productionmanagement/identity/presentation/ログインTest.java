package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import com.example.productionmanagement.database.ProductionDatabase;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** ログインできる利用者と、できない利用者。成否は監査ログに残る（US-36、NFR-S-30）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class ログインTest {

    private static final String PASSWORD = "correct-horse-battery";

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
    void 利用者を登録する() {
        登録する("login-active", "有効", encoder.encode(PASSWORD));
        登録する("login-stopped", "停止", encoder.encode(PASSWORD));
        登録する("login-unset", "有効", "!");
    }

    @Test
    void 許していない環境では画面に何も入力しておかない() throws Exception {
        String 画面 = mvc.perform(get("/login")).andReturn().getResponse().getContentAsString();

        assertThat(画面).contains("id=\"password\"").doesNotContain("value=\"admin\"", ProductionDatabase.ADMIN_PASSWORD);
    }

    @Test
    void 最初の管理者は渡された初期パスワードでログインできる() throws Exception {
        mvc.perform(formLogin().user("admin").password(ProductionDatabase.ADMIN_PASSWORD))
                .andExpect(authenticated().withUsername("admin"));
    }

    @Test
    void 有効な利用者はログインしてホームへ移り_成功が残る(CapturedOutput 出力) throws Exception {
        mvc.perform(formLogin().user("login-active").password(PASSWORD))
                .andExpect(authenticated().withUsername("login-active"))
                .andExpect(redirectedUrl("/"));

        assertThat(最後の監査ログ("login-active"))
                .containsEntry("操作", "ログイン成功")
                .containsEntry("結果", "成功")
                .containsEntry("本人", true)
                .containsEntry("日本時間", true);
        assertThat(出力).doesNotContain(PASSWORD);
    }

    /** 画面には理由を出さず、どの失敗も同じ行き先にする。理由は監査ログにだけ残す。 */
    @ParameterizedTest
    @CsvSource({
        "login-active,  違うパスワード, true,  パスワードの誤り",
        "login-stopped, correct-horse-battery, true,  停止中",
        "login-unset,   !, true,  パスワードが未設定",
        "nobody,        correct-horse-battery, false, 利用者がいない",
        "LOGIN-ACTIVE,  correct-horse-battery, false, 利用者がいない"
    })
    void ログインできない利用者は同じ画面へ戻り_理由が残る(String loginId, String 入力, boolean 本人, String 理由)
            throws Exception {
        失敗する(loginId, 入力);

        assertThat(最後の監査ログ(loginId))
                .containsEntry("操作", "ログイン失敗")
                .containsEntry("結果", "失敗")
                .containsEntry("本人", 本人)
                .containsEntry("備考", 理由);
    }

    @Test
    void 長すぎるIDと制御文字を含むIDも_列に収まる形で残る() throws Exception {
        String 目印 = UUID.randomUUID().toString();

        失敗する(目印 + "\u0000" + "あ".repeat(100), PASSWORD);

        assertThat(最後の監査ログ(目印 + "?" + "あ".repeat(13))).containsEntry("備考", "利用者がいない");
    }

    private void 失敗する(String loginId, String password) throws Exception {
        mvc.perform(formLogin().user(loginId).password(password))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    private Map<String, Object> 最後の監査ログ(String loginId) {
        return jdbcTemplate.queryForMap("""
                SELECT CAST("操作" AS VARCHAR) AS "操作", "結果", "備考", "利用者ID" IS NOT NULL AS "本人",
                       abs(extract(epoch FROM "操作日時" - (now() AT TIME ZONE 'Asia/Tokyo'))) < 60 AS "日本時間"
                FROM "監査ログデータ" WHERE "ログインID" = ? AND "テーブル名" = '利用者マスタ' AND "レコードID" = "ログインID"
                ORDER BY "ID" DESC LIMIT 1""", loginId);
    }

    private void 登録する(String loginId, String 状態, String ハッシュ) {
        jdbcTemplate.update("""
                INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "利用者状態",
                    "停止日時", "作成者", "更新者")
                VALUES (?, 'テスト利用者', '100', ?, CAST(? AS "利用者状態"),
                    CASE WHEN ? = '停止' THEN now() END, 'test', 'test')
                ON CONFLICT ("ログインID") DO NOTHING""", loginId, ハッシュ, 状態, 状態);
    }
}
