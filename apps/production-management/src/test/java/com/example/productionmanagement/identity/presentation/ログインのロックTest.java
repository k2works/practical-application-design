package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.identity.application.ログインの制限;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** 続けて 5 回失敗した利用者は、15 分の間ログインできない（NFR-S-04）。 */
@SpringBootTest
@AutoConfigureMockMvc
class ログインのロックTest {

    private static final String 利用者 = "login-lock";
    private static final String PASSWORD = "correct-horse-battery";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private ログインの制限 制限;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 失敗のない利用者を用意する() {
        jdbcTemplate.update("""
                INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "作成者", "更新者")
                VALUES (?, 'ロックの確認', '100', ?, 'test', 'test')
                ON CONFLICT ("ログインID") DO UPDATE SET "連続失敗回数" = 0, "ロック日時" = NULL""",
                利用者, encoder.encode(PASSWORD));
    }

    @Test
    void 五回続けて失敗すると_正しいパスワードでも入れない() throws Exception {
        続けて失敗する(4);
        assertThat(最後の備考()).isEqualTo("パスワードの誤り");
        続けて失敗する(1);
        assertThat(最後の備考()).isEqualTo("パスワードの誤り。5 回続いたのでロック");

        失敗する(PASSWORD);

        assertThat(最後の備考()).isEqualTo("ロック中");
        assertThat(回数()).isEqualTo(5);
    }

    @Test
    void 十五分たつと入れて_回数が戻る() throws Exception {
        続けて失敗する(5);
        jdbcTemplate.update("""
                UPDATE "利用者マスタ" SET "ロック日時" = "ロック日時" - INTERVAL '15 minutes' WHERE "ログインID" = ?""", 利用者);

        成功する();

        assertThat(jdbcTemplate.queryForMap("""
                SELECT "連続失敗回数", "ロック日時" FROM "利用者マスタ" WHERE "ログインID" = ?""", 利用者))
                .isEqualTo(回数だけ(0));
    }

    @Test
    void 途中で成功すると_また一回目から数える() throws Exception {
        続けて失敗する(4);
        成功する();
        続けて失敗する(4);

        成功する();
    }

    @Test
    void 同時の失敗も数え漏らさない() throws Exception {
        Callable<String> 失敗 = () -> 制限.失敗した(利用者);

        try (ExecutorService 並行 = Executors.newFixedThreadPool(4)) {
            List<String> 理由 = 並行.invokeAll(Collections.nCopies(4, 失敗)).stream().map(ログインのロックTest::受け取る).toList();
            assertThat(理由).containsOnly("パスワードの誤り");
        }

        assertThat(回数()).isEqualTo(4);
    }

    private static String 受け取る(Future<String> 結果) {
        return 結果.resultNow();
    }

    private static Map<String, Object> 回数だけ(int 回数) {
        Map<String, Object> 値 = new HashMap<>();
        値.put("連続失敗回数", 回数);
        値.put("ロック日時", null);
        return 値;
    }

    private void 成功する() throws Exception {
        mvc.perform(formLogin().user(利用者).password(PASSWORD)).andExpect(authenticated().withUsername(利用者));
    }

    private void 続けて失敗する(int 回数) throws Exception {
        for (int i = 0; i < 回数; i++) {
            失敗する("違うパスワード");
        }
    }

    private void 失敗する(String password) throws Exception {
        mvc.perform(formLogin().user(利用者).password(password))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    private Integer 回数() {
        return jdbcTemplate.queryForObject(
                "SELECT \"連続失敗回数\" FROM \"利用者マスタ\" WHERE \"ログインID\" = ?", Integer.class, 利用者);
    }

    private String 最後の備考() {
        return jdbcTemplate.queryForObject("""
                SELECT "備考" FROM "監査ログデータ" WHERE "ログインID" = ? ORDER BY "ID" DESC LIMIT 1""",
                String.class, 利用者);
    }
}
