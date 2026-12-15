package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** 初回のパスワード設定とセッションの時間（US-22、NFR-S-02、03、05）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 初回設定Test {

    private final String loginId = "first-" + UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void 初回設定前の利用者を用意する() {
        利用者の準備.初回設定前を用意する(jdbc, loginId, "店舗スタッフ");
    }

    @Test
    void 設定するまで業務の画面は開けない() throws Exception {
        mvc.perform(get("/").with(user(loginId))).andExpect(redirectedUrl("/password"));
        mvc.perform(get("/retail-sales").with(user(loginId))).andExpect(redirectedUrl("/password"));
        mvc.perform(get("/api/v1/products?name=a").with(user(loginId))).andExpect(status().isForbidden());
        mvc.perform(get("/password").with(user(loginId))).andExpect(status().isOk());
    }

    @Test
    void 設定すると業務の画面を開けて新しいパスワードで入れる() throws Exception {
        mvc.perform(設定する("shop-counter-2030", "shop-counter-2030")).andExpect(redirectedUrl("/"));

        mvc.perform(get("/retail-sales").with(user(loginId))).andExpect(status().isOk());
        mvc.perform(get("/password").with(user(loginId))).andExpect(redirectedUrl("/"));
        mvc.perform(formLogin().user(loginId).password("shop-counter-2030")).andExpect(redirectedUrl("/"));
        mvc.perform(formLogin().user(loginId).password("x")).andExpect(unauthenticated());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"監査ログデータ\""
                + " WHERE \"ログインID\" = ? AND CAST(\"操作\" AS VARCHAR) = '更新'", Integer.class, loginId))
                .isEqualTo(1);
    }

    @ParameterizedTest
    @CsvSource({
        "short, short, 8 文字以上",
        "password1, password1, 推測されやすい",
        "shop-counter-2030, shop-counter-2031, 一致しません"
    })
    void 規則に合わないパスワードは理由を示して受け付けない(String 新しい値, String 確認, String 理由) throws Exception {
        String 本文 = mvc.perform(設定する(新しい値, 確認))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(本文).contains(理由);
        mvc.perform(get("/retail-sales").with(user(loginId))).andExpect(redirectedUrl("/password"));
    }

    @Test
    void 初期パスワードと同じ値は使えない() throws Exception {
        jdbc.update("UPDATE \"利用者マスタ\" SET \"パスワードハッシュ\" = '{noop}initial-value-1' WHERE \"ログインID\" = ?", loginId);

        String 本文 = mvc.perform(設定する("initial-value-1", "initial-value-1"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(本文).contains("初期パスワードと違う");
    }

    @Test
    void 無操作で切る時間は店舗スタッフが8時間でほかは30分() throws Exception {
        利用者の準備.用意する(jdbc, "session-staff", "有効", "店舗スタッフ");
        利用者の準備.用意する(jdbc, "session-office", "有効", "経営");

        assertThat(ログインした時間("session-staff")).isEqualTo(8 * 60 * 60);
        assertThat(ログインした時間("session-office")).isEqualTo(30 * 60);
    }

    private int ログインした時間(String id) throws Exception {
        MockHttpSession セッション = (MockHttpSession) mvc.perform(formLogin().user(id).password("x"))
                .andReturn().getRequest().getSession(false);
        return Objects.requireNonNull(セッション).getMaxInactiveInterval();
    }

    private org.springframework.test.web.servlet.RequestBuilder 設定する(String 新しい値, String 確認) {
        return post("/password").with(user(loginId)).with(csrf())
                .param("password", 新しい値)
                .param("confirmation", 確認);
    }
}
