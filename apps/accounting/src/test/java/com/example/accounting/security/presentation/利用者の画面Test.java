package com.example.accounting.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("dev")
class 利用者の画面Test {

    private static final String 自分のパスワード = "correct-horse-battery";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mvc;

    @BeforeEach
    void 用意する() {
        記録の初期化.戻す(jdbcTemplate);
        mvc = 画面の呼び出し.用意する(context);
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 登録すると_仮のパスワードを次の画面に一回だけ出す() throws Exception {
        String 仮 = 登録する("zeirishi");

        assertThat(仮).hasSize(16);
        mvc.perform(get("/users").with(user("sekinin")))
                .andExpect(content().string(containsString("zeirishi")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString(仮))));
    }

    @Test
    void 画面の用語は_氏名と役割にそろえ_使える画面のない役割を示す() throws Exception {
        使い始めた人("zeirishi");

        mvc.perform(get("/users").with(user("sekinin")))
                .andExpect(content().string(containsString("<h1>利用者・権限</h1>")))
                .andExpect(content().string(containsString(">利用者・権限</a>")))
                .andExpect(content().string(containsString("<th>氏名</th>")))
                .andExpect(content().string(containsString("<th>役割</th>")))
                .andExpect(content().string(containsString("役割を変える")))
                .andExpect(content().string(containsString("販売担当者（今は使える画面がありません）")));
    }

    @Test
    void 切れた理由は_時間切れにも無効化にも合う文で示す() throws Exception {
        mvc.perform(get("/login?expired"))
                .andExpect(content().string(containsString("入れないときは、管理部門の責任者に確かめてください。")));
    }

    @Test
    void 誤った入力は_入力を残して理由を示す() throws Exception {
        mvc.perform(post("/users").with(user("sekinin")).with(csrf())
                        .param("loginId", "Z").param("name", "山田").param("contact", "").param("role", "税理士"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("利用者 ID は")))
                .andExpect(content().string(containsString("山田")));
    }

    @Test
    void 仮のパスワードの人は_決めるまで設定の画面だけを使う() throws Exception {
        MockHttpSession session = ログインする("zeirishi", 登録する("zeirishi"));

        mvc.perform(get("/trial-balance").session(session)).andExpect(redirectedUrl("/password"));
        mvc.perform(get("/").session(session)).andExpect(redirectedUrl("/password"));
        mvc.perform(post("/api/v1/journals").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden()).andExpect(content().string(containsString("パスワード")));
        mvc.perform(get("/password").session(session)).andExpect(status().isOk());
        パスワードを決める(session, "short", "short").andExpect(status().isUnprocessableContent());
        パスワードを決める(session, 自分のパスワード, "chigau-password")
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("一致しません")));

        パスワードを決める(session, 自分のパスワード, 自分のパスワード).andExpect(redirectedUrl("/"));

        mvc.perform(get("/trial-balance").session(session)).andExpect(status().isOk());
        mvc.perform(get("/password").session(session)).andExpect(redirectedUrl("/"));
    }

    @Test
    void 仮のパスワードを作り直すと_前のログインは次の操作で切れる() throws Exception {
        MockHttpSession session = 使い始めた人("zeirishi");

        mvc.perform(post("/users/zeirishi/password").with(user("sekinin")).with(csrf()))
                .andExpect(redirectedUrl("/users")).andExpect(flash().attributeExists("temporary"));

        mvc.perform(get("/trial-balance").session(session)).andExpect(redirectedUrl("/login?expired"));
    }

    @Test
    void 作り直した後は_前のログインから新しいパスワードを決められない() throws Exception {
        MockHttpSession session = 使い始めた人("zeirishi");
        MockHttpSession もう一つ = ログインする("zeirishi", 自分のパスワード);
        mvc.perform(post("/users/zeirishi/password").with(user("sekinin")).with(csrf()))
                .andExpect(redirectedUrl("/users"));

        mvc.perform(get("/password").session(session)).andExpect(redirectedUrl("/login?expired"));
        パスワードを決める(もう一つ, "another-password-1", "another-password-1")
                .andExpect(redirectedUrl("/login?expired"));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT \"初回設定済\" FROM \"利用者マスタ\" WHERE \"ログインID\" = 'zeirishi'", Boolean.class))
                .isFalse();
    }

    @Test
    void 責任者は_自分の仮のパスワードを作り直せない() throws Exception {
        mvc.perform(get("/users").with(user("sekinin")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("/users/sekinin/password"))))
                .andExpect(content().string(containsString("/users/keiri/password")));

        mvc.perform(post("/users/sekinin/password").with(user("sekinin")).with(csrf()))
                .andExpect(redirectedUrl("/users"))
                .andExpect(flash().attribute("error", containsString("自分の")))
                .andExpect(flash().attributeCount(1));
    }

    @Test
    void 無効にすると_次の操作から使えない() throws Exception {
        MockHttpSession session = 使い始めた人("zeirishi");
        MockHttpSession api = ログインする("zeirishi", 自分のパスワード);
        mvc.perform(get("/users/zeirishi/deactivate").with(user("sekinin")))
                .andExpect(content().string(containsString("無効にすると")));

        mvc.perform(post("/users/zeirishi/deactivate").with(user("sekinin")).with(csrf()))
                .andExpect(redirectedUrl("/users"));

        mvc.perform(get("/trial-balance").session(session)).andExpect(redirectedUrl("/login?expired"));
        mvc.perform(post("/api/v1/journals").session(api).with(csrf())).andExpect(status().isUnauthorized());
    }

    @Test
    void 役割を変え_最後の責任者は理由を示して断る() throws Exception {
        登録する("zeirishi");
        mvc.perform(post("/users/zeirishi/role").with(user("sekinin")).with(csrf()).param("role", "社長"))
                .andExpect(redirectedUrl("/users"));
        mvc.perform(post("/users/sekinin/deactivate").with(user("sekinin")).with(csrf()))
                .andExpect(redirectedUrl("/users"))
                .andExpect(flash().attribute("error", containsString("最後の")));
    }

    /** 押し間違いで、本人が入れなくなったり、権限が変わったりしないようにする。 */
    @Test
    void 仮のパスワードの作り直しと役割の変更は_確かめてから行う() throws Exception {
        登録する("zeirishi");

        mvc.perform(get("/users").with(user("sekinin"))).andExpect(content().string(allOf(
                containsString("action=\"/users/zeirishi/password\" method=\"get\""),
                containsString("action=\"/users/zeirishi/role\" method=\"get\""))));
        mvc.perform(get("/users/zeirishi/password").with(user("sekinin")))
                .andExpect(content().string(allOf(
                        containsString("zeirishi の仮のパスワードを作り直しますか？"),
                        containsString("action=\"/users/zeirishi/password\" method=\"post\""))));
        mvc.perform(get("/users/zeirishi/role").with(user("sekinin")).param("role", "社長"))
                .andExpect(content().string(allOf(
                        containsString("zeirishi の役割を「社長」に変えますか？"),
                        containsString("name=\"role\" value=\"社長\""))));
    }

    private MockHttpSession 使い始めた人(String loginId) throws Exception {
        MockHttpSession session = ログインする(loginId, 登録する(loginId));
        パスワードを決める(session, 自分のパスワード, 自分のパスワード);
        return session;
    }

    private org.springframework.test.web.servlet.ResultActions パスワードを決める(
            MockHttpSession session, String 値, String 確認) throws Exception {
        return mvc.perform(post("/password").session(session).with(csrf())
                .param("password", 値).param("confirmation", 確認));
    }

    private String 登録する(String loginId) throws Exception {
        MvcResult 結果 = mvc.perform(post("/users").with(user("sekinin")).with(csrf())
                        .param("loginId", loginId).param("name", "見本").param("contact", "").param("role", "税理士"))
                .andExpect(redirectedUrl("/users")).andReturn();
        return String.valueOf(結果.getFlashMap().get("temporary"));
    }

    private MockHttpSession ログインする(String loginId, String password) throws Exception {
        MvcResult 結果 = mvc.perform(post("/login").with(csrf())
                        .param("username", loginId).param("password", password))
                .andExpect(redirectedUrl("/")).andReturn();
        return (MockHttpSession) 結果.getRequest().getSession(false);
    }
}
