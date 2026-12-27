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

/** 製品の画面（S-11）。登録と、入力の誤りの示し方。 */
@SpringBootTest
@ActiveProfiles("dev")
class 製品画面Test {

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
    void 登録すると_系列の名称と税区分の名称と一緒に一覧に出る() throws Exception {
        登録する("P-001", "W 製品", "", "基礎化粧品", "10").andExpect(redirectedUrl("/products"));

        画面を開く().andExpect(content().string(allOf(
                containsString("<td>P-001</td>"), containsString("<td>W 製品</td>"),
                containsString("<td>基礎化粧品</td>"), containsString("<option value=\"F-01\">基礎化粧品</option>"),
                not(containsString("<td>10</td>")))));
    }

    @Test
    void 誤りは一度に示し_入力を残す() throws Exception {
        断られる(登録する("p1", "", "", "", ""), "コードは、半角の英大文字・数字・ハイフンで 10 文字までで入力してください。")
                .andExpect(content().string(allOf(
                        containsString("名称を入力してください。"), containsString("どちらか一方にしてください。"),
                        containsString("value=\"p1\""))));
    }

    @Test
    void 登録済みのコードは理由を示して断る() throws Exception {
        登録する("P-001", "W 製品", "", "基礎化粧品", "");

        断られる(登録する("P-001", "別の製品", "F-01", "", ""),
                "コード P-001 は、すでに登録されています。別のコードを入力してください。")
                .andExpect(content().string(containsString("<option value=\"F-01\" selected=\"selected\">")));
    }

    @Test
    void 照会だけの役割には_一覧だけを出す() throws Exception {
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"役割\" = '社長' WHERE \"ログインID\" = 'keiri'");

        画面を開く().andExpect(content().string(not(containsString("action=\"/products\""))));
    }

    private ResultActions 画面を開く() throws Exception {
        return mvc.perform(get("/products").with(user("keiri"))).andExpect(status().isOk());
    }

    private ResultActions 登録する(String コード, String 名称, String 系列, String 新しい系列名, String 税区分)
            throws Exception {
        return mvc.perform(post("/products").with(user("keiri")).with(csrf())
                .param("code", コード).param("name", 名称).param("line", 系列)
                .param("newLine", 新しい系列名).param("tax", 税区分));
    }

    private static ResultActions 断られる(ResultActions 結果, String 文) throws Exception {
        return 結果.andExpect(status().isUnprocessableContent()).andExpect(content().string(containsString(文)));
    }
}
