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

/** デモ環境は、入力しておくと明示した場合に、渡したパスワードを画面に入力しておく。 */
@SpringBootTest(properties = {
        "sales.initial-passwords-random=false",
        "sales.login.prefill-given-password=true"
})
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class デモ環境の入力済みTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
    }

    @Test
    void ログインの画面に渡したパスワードを入力しておく() throws Exception {
        String 画面 = mvc.perform(get("/login")).andReturn().getResponse().getContentAsString();

        assertThat(画面).contains("value=\"staff\"", "value=\"" + PASSWORD + "\"");
    }
}
