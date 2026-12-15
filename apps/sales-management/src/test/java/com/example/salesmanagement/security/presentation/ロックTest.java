package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import com.example.salesmanagement.固定した時計;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** ログインの失敗の記録とロック（US-22、US-25）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class ロックTest {

    private static final String 正しい = "x";

    private final String loginId = "lock-" + UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void 利用者を用意する() {
        利用者の準備.用意する(jdbc, loginId, "有効", "店舗スタッフ");
    }

    @AfterEach
    void 時計を戻す() {
        固定した時計.戻す();
    }

    @Test
    void 連続5回の失敗で正しいパスワードでも15分ログインできない() throws Exception {
        失敗する(5);

        ログインすると(正しい, "/login?locked");
        固定した時計.進める(Duration.ofMinutes(15));
        ログインすると(正しい, "/");
    }

    @Test
    void 成功すると失敗の回数は戻る() throws Exception {
        失敗する(4);
        ログインすると(正しい, "/");
        失敗する(4);

        ログインすると(正しい, "/");
    }

    @Test
    void ログインの成否が監査ログに残る() throws Exception {
        失敗する(5);
        ログインすると(正しい, "/login?locked");

        assertThat(記録("ログイン失敗")).hasSize(6).contains("ロックした", "ロック中");
    }

    @Test
    void 成功も監査ログに残る() throws Exception {
        ログインすると(正しい, "/");

        assertThat(記録("ログイン成功")).hasSize(1);
    }

    @Test
    void 存在しないログインIDの失敗も残る() throws Exception {
        String 不明 = "unknown-" + UUID.randomUUID().toString().substring(0, 8);

        mvc.perform(formLogin().user(不明).password("no")).andExpect(redirectedUrl("/login?error"));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"監査ログデータ\""
                + " WHERE \"ログインID\" = ? AND \"利用者ID\" IS NULL", Integer.class, 不明)).isEqualTo(1);
    }

    private void 失敗する(int 回数) throws Exception {
        for (int 回 = 0; 回 < 回数; 回++) {
            ログインすると("wrong", "/login?error");
        }
    }

    private void ログインすると(String password, String 行き先) throws Exception {
        mvc.perform(formLogin().user(loginId).password(password)).andExpect(redirectedUrl(行き先));
    }

    private List<String> 記録(String 操作) {
        return jdbc.queryForList("SELECT COALESCE(\"備考\", '') FROM \"監査ログデータ\""
                + " WHERE \"ログインID\" = ? AND CAST(\"操作\" AS VARCHAR) = ?", String.class, loginId, 操作);
    }
}
