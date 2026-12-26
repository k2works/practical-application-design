package com.example.accounting.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;

/** 開発環境では、起動のたびに作ったパスワードをログインの画面に入力しておく。 */
@SpringBootTest
@ActiveProfiles("dev")
class 開発環境の入力済みTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 入力済みの値のままログインできる() throws Exception {
        String 画面 = ログインの画面();

        画面の呼び出し.用意する(context)
                .perform(formLogin().user(入力済みの値(画面, "username")).password(入力済みの値(画面, "password")))
                .andExpect(authenticated().withUsername("keiri"));
    }

    private static String 入力済みの値(String html, String 項目) {
        Matcher matcher = Pattern.compile("name=\"" + 項目 + "\"[^>]*value=\"([^\"]+)\"").matcher(html);
        assertThat(matcher.find()).as("%s の入力済みの値", 項目).isTrue();
        return matcher.group(1);
    }

    private String ログインの画面() throws Exception {
        return 画面の呼び出し.用意する(context).perform(get("/login")).andReturn().getResponse().getContentAsString();
    }
}
