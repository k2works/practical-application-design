package com.example.accounting.period.presentation;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 会計期間の画面（S-10）で、年度と 12 期間を作り、状態を一覧する。 */
@SpringBootTest
@ActiveProfiles("dev")
class 会計期間画面Test {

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
    void 年度がないときは_まだないことを示す() throws Exception {
        画面を開く().andExpect(content().string(containsString("会計年度は、まだありません。")));
    }

    @Test
    void 年度を作ると_12期間と状態を一覧する() throws Exception {
        作る("2027-04-01").andExpect(redirectedUrl("/fiscal-periods"))
                .andExpect(flash().attribute("message", "2028 年 3 月期の会計年度と 12 の期間を作成しました。"));

        画面を開く().andExpect(content().string(allOf(
                containsString("2028 年 3 月期"), containsString("2027-04-30"),
                containsString("2028-02-29"), containsString("記帳可"))));
    }

    @ParameterizedTest
    @CsvSource({
            "'',年度の開始日を入力してください。",
            "2027/04/01,年度の開始日を入力してください。",
            "2027-04-02,開始日は、月の初日（1 日）にしてください。",
            "0027-04-01,年は 4 桁で入力してください。"})
    void 開始日の誤りは理由を示し_入力を残す(String 開始日, String 理由) throws Exception {
        作る(開始日).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(allOf(
                        containsString(理由), containsString("value=\"" + 開始日 + "\""))));
    }

    @Test
    void 同じ年度をもう一度作ると理由を示して断る() throws Exception {
        作る("2027-04-01");

        作る("2027-04-01").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("2027 年に始まる会計年度は、すでに作られています。")));
    }

    private ResultActions 画面を開く() throws Exception {
        return mvc.perform(get("/fiscal-periods").with(user("sekinin"))).andExpect(status().isOk());
    }

    private ResultActions 作る(String 開始日) throws Exception {
        return mvc.perform(post("/fiscal-periods").with(user("sekinin")).with(csrf()).param("startDate", 開始日));
    }
}
