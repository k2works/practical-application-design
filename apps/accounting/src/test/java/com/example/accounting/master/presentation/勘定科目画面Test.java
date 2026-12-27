package com.example.accounting.master.presentation;

import static org.assertj.core.api.Assertions.assertThat;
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
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 勘定科目の画面（S-09）。登録と、入力の誤りの示し方。 */
@SpringBootTest
@ActiveProfiles("dev")
class 勘定科目画面Test {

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
    void 登録すると一覧に出て_登録した人が残る() throws Exception {
        登録する("62100", "広告宣伝費", "費用", "固定費", "520").andExpect(redirectedUrl("/accounts"));

        画面を開く().andExpect(content().string(allOf(
                containsString("62100"), containsString("広告宣伝費"), containsString("固定費"), containsString("520"))));
        assertThat(登録した人("62100")).containsExactly("keiri");
    }

    @Test
    void 取引先が必須の科目を登録できる() throws Exception {
        mvc.perform(post("/accounts").with(user("keiri")).with(csrf())
                .param("code", "11410").param("name", "売掛金").param("element", "資産")
                .param("partnerRequired", "true")).andExpect(status().is3xxRedirection());

        assertThat(jdbcTemplate.queryForObject(
                "SELECT \"取引先必須\" FROM \"勘定科目マスタ\" WHERE \"勘定科目コード\" = '11410'", Boolean.class)).isTrue();
    }

    @Test
    void 表示順を空にするとコードと同じになる() throws Exception {
        登録する("11410", "売掛金", "資産", "", "").andExpect(redirectedUrl("/accounts"));

        assertThat(jdbcTemplate.queryForObject(
                "SELECT \"表示順\" FROM \"勘定科目マスタ\" WHERE \"勘定科目コード\" = '11410'", Integer.class))
                .isEqualTo(11410);
    }

    @Test
    void 費用の区分がない費用の科目は断り_入力を残す() throws Exception {
        断られる(登録する("62100", "広告宣伝費", "費用", "", "520"),
                "費用の科目は、費用の区分（変動費・固定費・対象外）を選んでください。")
                .andExpect(content().string(allOf(
                        containsString("value=\"62100\""), containsString("value=\"広告宣伝費\""),
                        containsString("value=\"520\""), containsString("<option value=\"費用\" selected"))));
        assertThat(登録した人("62100")).isEmpty();
    }

    @Test
    void 登録済みのコードは理由を示して断る() throws Exception {
        登録する("11410", "売掛金", "資産", "", "");

        断られる(登録する("11410", "別の名前", "資産", "", ""),
                "コード 11410 は、すでに登録されています。別のコードを入力してください。");
    }

    @Test
    void 複数の誤りは一度に示す() throws Exception {
        断られる(登録する("114", "", "", "", ""), "コードは、1〜9 で始まる 5 桁の数字（半角）で入力してください。")
                .andExpect(content().string(allOf(
                        containsString("名称を入力してください。"), containsString("区分を選んでください。"))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "abc", "1.5", "99999999999"})
    void 表示順が整数でないと断る(String 表示順) throws Exception {
        断られる(登録する("11410", "売掛金", "資産", "", 表示順), "表示順は 1 以上の整数で入力してください。");
    }

    @Test
    void 名称のタグは文字として表示する() throws Exception {
        登録する("11410", "<b>売掛金</b>", "資産", "", "");

        画面を開く().andExpect(content().string(allOf(
                containsString("&lt;b&gt;売掛金"), not(containsString("<b>売掛金")))));
    }

    private ResultActions 画面を開く() throws Exception {
        return mvc.perform(get("/accounts").with(user("keiri"))).andExpect(status().isOk());
    }

    private ResultActions 登録する(String コード, String 名称, String 区分, String 費用の区分, String 表示順)
            throws Exception {
        return mvc.perform(post("/accounts").with(user("keiri")).with(csrf())
                .param("code", コード).param("name", 名称).param("element", 区分)
                .param("costCategory", 費用の区分).param("displayOrder", 表示順));
    }

    private static ResultActions 断られる(ResultActions 結果, String 文) throws Exception {
        return 結果.andExpect(status().isUnprocessableContent()).andExpect(content().string(containsString(文)));
    }

    private List<String> 登録した人(String コード) {
        return jdbcTemplate.queryForList(
                "SELECT \"作成者\" FROM \"勘定科目マスタ\" WHERE \"勘定科目コード\" = ?", String.class, コード);
    }
}
