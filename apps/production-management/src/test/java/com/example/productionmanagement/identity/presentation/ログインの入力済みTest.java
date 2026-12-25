package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.example.productionmanagement.database.ProductionDatabase;
import org.junit.jupiter.api.Test;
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
}
