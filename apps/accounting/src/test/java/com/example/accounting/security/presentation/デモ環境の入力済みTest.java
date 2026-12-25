package com.example.accounting.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.example.accounting.testsupport.画面の呼び出し;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.context.WebApplicationContext;

/** デモ環境では、渡した初期パスワードをログインの画面に入力しておく（ADR-011）。 */
@SpringBootTest
@ActiveProfiles("demo")
class デモ環境の入力済みTest {

    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final String 責任者のパスワード = UUID.randomUUID().toString();

    @Autowired
    private WebApplicationContext context;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.keiri", () -> PASSWORD);
        registry.add("accounting.initial-passwords.sekinin", () -> 責任者のパスワード);
    }

    @Test
    void 利用者IDと渡したパスワードを入力しておく() throws Exception {
        assertThat(ログインの画面()).contains("value=\"keiri\"", "value=\"" + PASSWORD + "\"");
    }

    @Test
    void 責任者のパスワードは画面に出さない() throws Exception {
        assertThat(ログインの画面()).doesNotContain("sekinin").doesNotContain(責任者のパスワード);
    }

    private String ログインの画面() throws Exception {
        return 画面の呼び出し.用意する(context).perform(get("/login")).andReturn().getResponse().getContentAsString();
    }
}
