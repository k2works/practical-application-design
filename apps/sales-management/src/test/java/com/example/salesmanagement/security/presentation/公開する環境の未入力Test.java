package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** デモ環境は dev でもランダムな値を作らない。渡したパスワードを画面に出さない。 */
@SpringBootTest(properties = "sales.initial-passwords-random=false")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 公開する環境の未入力Test {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
    }

    @Test
    void ログインの画面に入力済みの値を出さない() throws Exception {
        String 画面 = mvc.perform(get("/login")).andReturn().getResponse().getContentAsString();

        assertThat(画面).doesNotContain(PASSWORD).doesNotContain("value=\"staff\"");
    }
}
