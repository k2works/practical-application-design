package com.example.salesmanagement.security.presentation;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** ログインできる利用者と、拒否する利用者（US-22）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 認証Test {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void initialPasswords(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.senmu", () -> PASSWORD);
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
    }

    @AfterEach
    void 利用者を有効に戻す() {
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"利用者状態\" = '有効'");
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"パスワードハッシュ\" = ? WHERE \"ログインID\" = 'staff'", 元のハッシュ);
    }

    private String 元のハッシュ;

    @BeforeEach
    void 元のハッシュを覚える() {
        元のハッシュ = jdbcTemplate.queryForObject(
                "SELECT \"パスワードハッシュ\" FROM \"利用者マスタ\" WHERE \"ログインID\" = 'staff'", String.class);
    }

    @Test
    void 専務と店舗スタッフはログインでき_店頭販売へ移る() throws Exception {
        for (String loginId : new String[] {"senmu", "staff"}) {
            mvc.perform(formLogin().user(loginId).password(PASSWORD))
                    .andExpect(authenticated().withUsername(loginId))
                    .andExpect(redirectedUrl("/"));
        }
    }

    @Test
    void 違うパスワードは拒否する() throws Exception {
        拒否される("staff", PASSWORD + "x");
    }

    @Test
    void 存在しないログインIDは拒否する() throws Exception {
        拒否される("nobody", PASSWORD);
    }

    @Test
    void 停止された利用者は拒否する() throws Exception {
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"利用者状態\" = '停止' WHERE \"ログインID\" = 'staff'");

        拒否される("staff", PASSWORD);
    }

    @Test
    void パスワードが未設定の利用者は_例外にならず拒否される() throws Exception {
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"パスワードハッシュ\" = '!' WHERE \"ログインID\" = 'staff'");

        拒否される("staff", PASSWORD);
    }

    /** 理由を知らせないため、どの拒否も同じ画面へ移る。 */
    private void 拒否される(String loginId, String password) throws Exception {
        mvc.perform(formLogin().user(loginId).password(password))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }
}
