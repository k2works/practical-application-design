package com.example.accounting.security.presentation;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import com.example.accounting.testsupport.画面の呼び出し;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.context.WebApplicationContext;

/** 開発とデモ以外では、初期パスワードのまま使い続けられない（IT3 の決定 4）。 */
@SpringBootTest(properties = {
    "accounting.initial-passwords-random=false", "accounting.initial-passwords-require-change=true"
})
@ActiveProfiles("dev")
class 初回の変更の必須化Test {

    @Autowired
    private WebApplicationContext context;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.keiri", () -> UUID.randomUUID().toString());
    }

    @Test
    void 初期パスワードを設定した利用者は_画面を使う前にパスワードの設定へ移る() throws Exception {
        画面の呼び出し.用意する(context).perform(get("/journals/new").with(user("keiri")))
                .andExpect(redirectedUrl("/password"));
    }
}
