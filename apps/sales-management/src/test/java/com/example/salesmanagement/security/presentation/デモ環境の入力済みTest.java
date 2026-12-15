package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** デモ環境は、`demo` プロファイルだけで、渡したパスワードの入力と安全な Cookie の設定になる。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class デモ環境の入力済みTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @Autowired
    private MockMvc mvc;

    @Autowired
    private Environment environment;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
    }

    @Test
    void ログインの画面に渡したパスワードを入力しておく() throws Exception {
        String 画面 = mvc.perform(get("/login")).andReturn().getResponse().getContentAsString();

        assertThat(画面).contains("value=\"staff\"", "value=\"" + PASSWORD + "\"");
    }

    @Test
    void 公開する環境向けの設定になる() {
        assertThat(environment.getProperty("sales.initial-passwords-random", Boolean.class, false)).isFalse();
        assertThat(environment.getProperty("server.servlet.session.cookie.secure")).isEqualTo("true");
        assertThat(environment.getProperty("server.forward-headers-strategy")).isEqualTo("native");
    }
}
