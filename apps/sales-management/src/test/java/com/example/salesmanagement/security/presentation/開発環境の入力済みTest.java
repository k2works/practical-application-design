package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** 開発環境では、ログインの画面に ID とパスワードが入力されている。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 開発環境の入力済みTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void 入力済みの値のままログインできる() throws Exception {
        String 画面 = mvc.perform(get("/login")).andReturn().getResponse().getContentAsString();

        String loginId = 入力済みの値(画面, "username");
        String password = 入力済みの値(画面, "password");

        assertThat(loginId).isEqualTo("staff");
        mvc.perform(formLogin().user(loginId).password(password)).andExpect(authenticated());
    }

    @Test
    void 専務と店舗スタッフを選べる() throws Exception {
        String 画面 = mvc.perform(get("/login")).andReturn().getResponse().getContentAsString();

        assertThat(画面).contains("利用者を選ぶ").contains("value=\"senmu\"").contains("value=\"staff\"");
    }

    private static String 入力済みの値(String html, String 項目) {
        Matcher matcher = Pattern.compile("name=\"" + 項目 + "\"[^>]*value=\"([^\"]+)\"").matcher(html);
        assertThat(matcher.find()).as("%s の入力済みの値", 項目).isTrue();
        return matcher.group(1);
    }
}
