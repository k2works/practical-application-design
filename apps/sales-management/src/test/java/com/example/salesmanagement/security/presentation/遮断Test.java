package com.example.salesmanagement.security.presentation;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** ログインしないと業務の画面と API を使えない。更新にはトークンが要る。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 遮断Test {

    @Autowired
    private MockMvc mvc;

    @Test
    void 未ログインで画面を開くとログインの画面へ移る() throws Exception {
        mvc.perform(get("/retail-sales"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void 未ログインのAPIは移さずに401を返す() throws Exception {
        mvc.perform(get("/api/v1/products")).andExpect(status().isUnauthorized());
    }

    @Test
    void ログインの画面と稼働の確認はログインせずに開ける() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("ログイン ID")));
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void ログアウトの後の画面はログインせずに開ける() throws Exception {
        mvc.perform(get("/login?logout"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("ログアウトしました")));
    }

    @Test
    void ログインすると店頭販売の画面に利用者とログアウトが出る() throws Exception {
        mvc.perform(get("/retail-sales").with(user("staff")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("staff")))
                .andExpect(content().string(Matchers.containsString("ログアウト")));
    }

    @Test
    void トークンの無い更新は拒否する() throws Exception {
        mvc.perform(post("/api/v1/products").with(user("staff"))).andExpect(status().isForbidden());
        mvc.perform(post("/logout").with(user("staff"))).andExpect(status().isForbidden());
    }

    @Test
    void トークンがあれば拒否しない() throws Exception {
        // 認証、認可、CSRF を通ったことは、中身のない要求が入力の誤り（400）になることで確かめる。
        mvc.perform(post("/api/v1/retail-sales/preview").with(user("staff")).with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ログアウトするとログインの画面へ戻る() throws Exception {
        mvc.perform(logout()).andExpect(redirectedUrl("/login?logout"));
    }
}
