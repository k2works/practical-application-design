package com.example.productionmanagement.identity.presentation;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** ログインしないと使えない。更新にはトークンが要り、一覧にない URL はログインしていても拒否する。 */
@SpringBootTest
@AutoConfigureMockMvc
class 遮断Test {

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/orders", "/actuator", "/actuator/env"})
    void 未ログインで画面を開くとログインの画面へ移る(String 画面) throws Exception {
        mvc.perform(get(画面)).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
    }

    @Test
    void 未ログインのAPIは移さずに401を返す() throws Exception {
        mvc.perform(get("/api/v1/orders")).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/login", "/css/app.css", "/actuator/health"})
    void 公開する画面はログインせずに開ける(String 画面) throws Exception {
        mvc.perform(get(画面)).andExpect(status().isOk());
    }

    @Test
    void ホームに利用者名とログアウトが出る() throws Exception {
        mvc.perform(get("/").with(user("admin")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("管理者")))
                .andExpect(content().string(containsString("ログアウト")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/orders/unknown", "/api/v1/orders", "/actuator/env"})
    void 一覧にないURLはログインしていても拒否する(String パス) throws Exception {
        mvc.perform(get(パス).with(user("admin"))).andExpect(status().isForbidden());
        mvc.perform(post(パス).with(user("admin")).with(csrf())).andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/login", "/logout"})
    void トークンのない更新は拒否する(String パス) throws Exception {
        mvc.perform(post(パス).with(user("admin"))).andExpect(status().isForbidden());
    }

    @Test
    void ログアウトするとログインの画面へ戻る() throws Exception {
        mvc.perform(logout()).andExpect(redirectedUrl("/login?logout"));
        mvc.perform(get("/login?logout")).andExpect(content().string(containsString("ログアウトしました")));
    }

    @Test
    void 応答は保存させず_外部のスクリプトと埋め込みを許さない() throws Exception {
        mvc.perform(get("/").with(user("admin")))
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andExpect(header().string("Content-Security-Policy", containsString("script-src 'self'")))
                .andExpect(header().string("Content-Security-Policy", containsString("style-src 'self'")))
                .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")));
    }
}
