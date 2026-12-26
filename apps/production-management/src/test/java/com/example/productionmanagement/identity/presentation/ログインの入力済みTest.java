package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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

/** 手元とデモ環境だけで、ログインの画面に管理者の値を入力しておく（ADR-009）。 */
@SpringBootTest(properties = "prodmgmt.login.prefill=true")
@AutoConfigureMockMvc
class ログインの入力済みTest {

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void 許した環境では管理者のログインIDとパスワードが入力してある() throws Exception {
        String 画面 = mvc.perform(get("/login")).andReturn().getResponse().getContentAsString();

        assertThat(画面)
                .containsPattern("<input id=\"username\"[^>]*value=\"admin\"")
                .containsPattern("<input id=\"password\"[^>]*value=\"" + ProductionDatabase.ADMIN_PASSWORD + "\"");
    }

    /** 1 人が変えると、画面に入力してある値で、ほかの人がログインできなくなる。 */
    @Test
    void 許した環境では管理者のパスワードを変えられない() throws Exception {
        mvc.perform(post("/password").with(user("admin")).with(csrf())
                        .param("current", ProductionDatabase.ADMIN_PASSWORD)
                        .param("next", "my-own-long-secret").param("confirm", "my-own-long-secret"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("変えられません")));

        mvc.perform(formLogin().user("admin").password(ProductionDatabase.ADMIN_PASSWORD)).andExpect(authenticated());
    }

    @ParameterizedTest
    @ValueSource(strings = {"stop", "password-reset"})
    void 許した環境では_画面に入力してある管理者を止められない(String 操作) throws Exception {
        mvc.perform(post("/users/admin/{action}", 操作).with(user("admin").roles("管理者")).with(csrf()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("変えられません")));
    }
}
