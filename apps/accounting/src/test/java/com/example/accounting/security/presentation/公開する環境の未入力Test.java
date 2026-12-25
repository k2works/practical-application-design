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

/** 明示して許さない環境では、渡した初期パスワードをログインの画面に出さない。 */
@SpringBootTest(properties = "accounting.initial-passwords-random=false")
@ActiveProfiles("dev")
class 公開する環境の未入力Test {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @Autowired
    private WebApplicationContext context;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.keiri", () -> PASSWORD);
    }

    @Test
    void パスワードも利用者IDも画面に出さない() throws Exception {
        assertThat(ログインの画面()).doesNotContain(PASSWORD).doesNotContain("keiri");
    }

    private String ログインの画面() throws Exception {
        return 画面の呼び出し.用意する(context).perform(get("/login")).andReturn().getResponse().getContentAsString();
    }
}
