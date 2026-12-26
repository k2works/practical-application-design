package com.example.accounting.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.監査の読み取り;
import com.example.accounting.testsupport.記録の初期化;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

/** ログインできる利用者と、拒否する利用者（US-23）。責任者のパスワードは未設定のままにする。 */
@SpringBootTest(properties = "accounting.initial-passwords-random=false")
@ActiveProfiles("dev")
class 認証Test {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mvc;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.keiri", () -> PASSWORD);
    }

    @BeforeEach
    void 呼び出しを用意する() {
        mvc = 画面の呼び出し.用意する(context);
    }

    @AfterEach
    void 利用者を有効に戻す() {
        記録の初期化.戻す(jdbcTemplate);
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"利用者状態\" = '有効'");
    }

    @Test
    void 正しいパスワードでログインすると_最初の画面へ移る() throws Exception {
        mvc.perform(formLogin().user("keiri").password(PASSWORD))
                .andExpect(authenticated().withUsername("keiri"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void 違うパスワードは拒否する() throws Exception {
        拒否される("keiri", PASSWORD + "x");
    }

    @Test
    void 存在しない利用者は拒否する() throws Exception {
        拒否される("nobody", PASSWORD);
    }

    @Test
    void パスワードが未設定の利用者は拒否する() throws Exception {
        拒否される("sekinin", "!");
    }

    @Test
    void 停止された利用者は拒否する() throws Exception {
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"利用者状態\" = '停止' WHERE \"ログインID\" = 'keiri'");

        拒否される("keiri", PASSWORD);
    }

    /** ロックされたことも知らせない。ロックの決まりは、どの拒否の画面にも出す。 */
    @Test
    void 五回続けて失敗すると_正しいパスワードでも拒否する() throws Exception {
        続けて失敗する(5);

        拒否される("keiri", PASSWORD);

        mvc.perform(get("/login?error"))
                .andExpect(content().string(containsString("5 回続けて失敗すると、15 分の間は使えません。")));
    }

    @Test
    void 成功と失敗を監査に残す() throws Exception {
        拒否される("keiri", PASSWORD + "x");
        mvc.perform(formLogin().user(" keiri ").password(PASSWORD)).andExpect(authenticated());

        assertThat(監査の読み取り.すべて(jdbcTemplate)).containsExactly("keiri/ログイン失敗/失敗", "keiri/ログイン成功/成功");
    }

    private void 続けて失敗する(int 回数) throws Exception {
        for (String 誤り : Collections.nCopies(回数, PASSWORD + "x")) {
            拒否される("keiri", 誤り);
        }
    }

    /** 理由を知らせないため、どの拒否も同じ画面へ移り、同じ文を出す。 */
    private void 拒否される(String loginId, String password) throws Exception {
        mvc.perform(formLogin().user(loginId).password(password))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
        mvc.perform(get("/login?error"))
                .andExpect(content().string(containsString("ログインできませんでした。利用者 ID とパスワードを確かめてください。")));
    }
}
