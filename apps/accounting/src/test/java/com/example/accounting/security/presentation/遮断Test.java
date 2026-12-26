package com.example.accounting.security.presentation;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.testsupport.画面の呼び出し;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

/** ログインしないと業務の画面と API を使えない。更新にはトークンが要る。 */
@SpringBootTest
@ActiveProfiles("dev")
class 遮断Test {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void 呼び出しを用意する() {
        mvc = 画面の呼び出し.用意する(context);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/journals/new", "/", "/まだ無い画面"})
    void 未ログインで画面を開くとログインの画面へ移る(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
    }

    @Test
    void 未ログインのAPIは移さずに401を返す() throws Exception {
        mvc.perform(get("/api/v1/journals")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/journals").with(csrf())).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/login", "/actuator/health"})
    void ログインの画面と稼働の確認は未ログインで開ける(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isOk());
    }

    @Test
    void トークンのない更新はログインしていても拒否する() throws Exception {
        mvc.perform(post("/api/v1/journals").with(user("keiri"))).andExpect(status().isForbidden());
    }

    /** ログインが切れた後にボタンを押すと、トークンが合わなくなる。 */
    @ParameterizedTest
    @ValueSource(strings = {"/login", "/logout", "/accounts"})
    void トークンのない画面の操作は_ログインの画面へ移り理由を示す(String path) throws Exception {
        mvc.perform(post(path)).andExpect(status().isFound()).andExpect(redirectedUrl("/login?expired"));
        mvc.perform(get("/login?expired")).andExpect(content().string(containsString("ログインが切れたため")));
    }

    @Test
    void 仕訳入力の画面はAPIのためのトークンを持つ() throws Exception {
        mvc.perform(get("/journals/new").with(user("keiri")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<meta name=\"_csrf\" content=\"")));
    }

    @Test
    void ログアウトするとログインの画面へ移る() throws Exception {
        mvc.perform(logout()).andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void 先頭の住所から入ると_仕訳入力へ移る() throws Exception {
        mvc.perform(get("/").with(user("keiri"))).andExpect(redirectedUrl("/journals/new"));
    }
}
