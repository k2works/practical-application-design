package com.example.accounting.master.presentation;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 取引先の画面（S-12）。登録と、入力の誤りの示し方。 */
@SpringBootTest
@ActiveProfiles("dev")
class 取引先画面Test {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mvc;

    @BeforeEach
    void 呼び出しを用意する() {
        mvc = 画面の呼び出し.用意する(context);
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 登録すると_区分と登録番号と一緒に一覧に出る() throws Exception {
        登録する("C-001", "仕入先 B", "仕入先", " T1234567890123 ").andExpect(redirectedUrl("/partners"));
        登録する("C-002", "取り扱い店 A", "取り扱い店", "").andExpect(redirectedUrl("/partners"));

        画面を開く().andExpect(content().string(allOf(
                containsString("<td>C-001</td>"), containsString("<td>仕入先 B</td>"), containsString("<td>仕入先</td>"),
                containsString("<td>T1234567890123</td>"), containsString("<td>-</td>"),
                not(containsString("カナ")))));
    }

    @Test
    void 誤りは一度に示し_入力を残す() throws Exception {
        断られる(登録する("c1", "", "", "123"), "コードは、半角の英大文字・数字・ハイフンで 10 文字までで入力してください。")
                .andExpect(content().string(allOf(
                        containsString("名称を入力してください。"), containsString("区分を選んでください。"),
                        containsString("登録番号は、T と 13 桁の数字（半角）で入力してください。"),
                        containsString("value=\"123\""))));
    }

    @Test
    void 登録済みのコードは理由を示して断る() throws Exception {
        登録する("C-001", "取り扱い店 A", "取り扱い店", "");

        断られる(登録する("C-001", "別の相手", "OEM 委託先", ""),
                "コード C-001 は、すでに登録されています。別のコードを入力してください。")
                .andExpect(content().string(containsString("<option value=\"OEM 委託先\" selected=\"selected\">")));
    }

    @Test
    void 照会だけの役割には_一覧だけを出す() throws Exception {
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"役割\" = '社長' WHERE \"ログインID\" = 'keiri'");

        画面を開く().andExpect(content().string(not(containsString("action=\"/partners\""))));
    }

    private ResultActions 画面を開く() throws Exception {
        return mvc.perform(get("/partners").with(user("keiri"))).andExpect(status().isOk());
    }

    private ResultActions 登録する(String コード, String 名称, String 区分, String 番号) throws Exception {
        return mvc.perform(post("/partners").with(user("keiri")).with(csrf())
                .param("code", コード).param("name", 名称).param("kind", 区分).param("registration", 番号));
    }

    private static ResultActions 断られる(ResultActions 結果, String 文) throws Exception {
        return 結果.andExpect(status().isUnprocessableContent()).andExpect(content().string(containsString(文)));
    }
}
