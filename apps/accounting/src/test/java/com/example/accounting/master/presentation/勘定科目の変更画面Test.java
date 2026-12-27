package com.example.accounting.master.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("dev")
class 勘定科目の変更画面Test {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mvc;

    @BeforeEach
    void 科目を登録する() throws Exception {
        mvc = 画面の呼び出し.用意する(context);
        mvc.perform(post("/accounts").with(user("keiri")).with(csrf())
                        .param("code", "62100").param("name", "広告宣伝費").param("element", "費用")
                        .param("costCategory", "固定費").param("displayOrder", ""))
                .andExpect(redirectedUrl("/accounts"));
    }

    @AfterEach
    void 記録を戻す() {
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"役割\" = '管理部門の責任者' WHERE \"ログインID\" = 'sekinin'");
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 一覧の行から開き_更新すると一覧に反映される() throws Exception {
        mvc.perform(get("/accounts").with(user("keiri")))
                .andExpect(content().string(containsString("href=\"/accounts/62100\"")));
        mvc.perform(get("/accounts/62100").with(user("keiri")))
                .andExpect(content().string(containsString("広告宣伝費")))
                .andExpect(content().string(containsString("name=\"version\" value=\"1\"")));

        更新する("販売促進費", "変動費", "1").andExpect(redirectedUrl("/accounts"));

        mvc.perform(get("/accounts").with(user("keiri")))
                .andExpect(content().string(containsString("販売促進費")));
    }

    @Test
    void 取引先の要否を変えられる() throws Exception {
        mvc.perform(post("/accounts/62100").with(user("keiri")).with(csrf())
                .param("name", "広告宣伝費").param("costCategory", "固定費").param("displayOrder", "62100")
                .param("partnerRequired", "true").param("version", "1")).andExpect(status().is3xxRedirection());

        assertThat(jdbcTemplate.queryForObject(
                "SELECT \"取引先必須\" FROM \"勘定科目マスタ\" WHERE \"勘定科目コード\" = '62100'", Boolean.class)).isTrue();
    }

    @Test
    void 誤りと古い版は_理由を示して残さない() throws Exception {
        更新する("", "固定費", "1").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("名称を入力")));
        // 競合のときは、今の内容と版を出し直す。そのまま操作し直せるようにする。
        更新する("販売促進費", "固定費", "9").andExpect(status().isConflict())
                .andExpect(content().string(containsString("先に更新")))
                .andExpect(content().string(containsString("value=\"広告宣伝費\"")))
                .andExpect(content().string(containsString("name=\"version\" value=\"1\"")));
    }

    @Test
    void 無効にする前に_確かめる画面を挟む() throws Exception {
        mvc.perform(get("/accounts/62100").with(user("keiri")))
                .andExpect(content().string(containsString("action=\"/accounts/62100/deactivate\" method=\"get\"")));
        mvc.perform(get("/accounts/62100/deactivate").with(user("keiri")).param("version", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("広告宣伝費")))
                .andExpect(content().string(containsString("後で有効に戻せます")))
                .andExpect(content().string(containsString("method=\"post\"")));

        mvc.perform(get("/accounts").with(user("keiri"))).andExpect(content().string(not(containsString("無効"))));
    }

    @Test
    void 無効にすると_状態が変わり_仕訳の入力で選べない() throws Exception {
        mvc.perform(post("/accounts/62100/deactivate").with(user("keiri")).with(csrf()).param("version", "1"))
                .andExpect(redirectedUrl("/accounts"));

        mvc.perform(get("/accounts").with(user("keiri"))).andExpect(content().string(containsString("無効")));
        mvc.perform(get("/journals/new").with(user("keiri")))
                .andExpect(content().string(not(containsString("広告宣伝費"))));
    }

    @Test
    void 無効にした科目は_確かめてから有効に戻せる() throws Exception {
        mvc.perform(post("/accounts/62100/deactivate").with(user("keiri")).with(csrf()).param("version", "1"));
        mvc.perform(get("/accounts").with(user("keiri")))
                .andExpect(content().string(containsString("href=\"/accounts/62100/activate\"")));
        mvc.perform(get("/accounts/62100/activate").with(user("keiri")))
                .andExpect(content().string(containsString("広告宣伝費")))
                .andExpect(content().string(containsString("name=\"version\" value=\"2\"")));

        mvc.perform(post("/accounts/62100/activate").with(user("keiri")).with(csrf()).param("version", "1"))
                .andExpect(redirectedUrl("/accounts"))
                .andExpect(flash().attribute("error", containsString("先に更新")));
        mvc.perform(post("/accounts/62100/activate").with(user("keiri")).with(csrf()).param("version", "2"))
                .andExpect(redirectedUrl("/accounts"));

        mvc.perform(get("/journals/new").with(user("keiri")))
                .andExpect(content().string(containsString("広告宣伝費")));
        mvc.perform(get("/accounts/62100/activate").with(user("keiri")))
                .andExpect(flash().attribute("error", containsString("無効な科目ではありません")));
    }

    @Test
    void 照会だけの役割には_開くリンクを出さない() throws Exception {
        mvc.perform(get("/accounts").with(user("sekinin")))
                .andExpect(content().string(containsString("/accounts/62100")));
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"役割\" = '社長' WHERE \"ログインID\" = 'sekinin'");
        mvc.perform(get("/accounts").with(user("sekinin")))
                .andExpect(content().string(not(containsString("/accounts/62100"))));
    }

    private ResultActions 更新する(String 名称, String 費用の区分, String 版) throws Exception {
        return mvc.perform(post("/accounts/62100").with(user("keiri")).with(csrf())
                .param("name", 名称).param("costCategory", 費用の区分).param("displayOrder", "62100")
                .param("version", 版));
    }
}
