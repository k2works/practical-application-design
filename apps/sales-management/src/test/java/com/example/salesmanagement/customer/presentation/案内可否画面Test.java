package com.example.salesmanagement.customer.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** 案内可否の画面（US-10）。登録で選び、詳細で見て変える。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class 案内可否画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 顧客の登録 登録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 登録の画面で案内可否を選べ初期値は不可() throws Exception {
        mockMvc.perform(get("/customers/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("案内")))
                .andExpect(content().string(Matchers.matchesPattern("(?s).*value=\"不可\"[^>]*checked.*")));
    }

    @Test
    void 登録で可を選ぶと保存される() throws Exception {
        String 会員 = 新しい会員番号();

        mockMvc.perform(post("/customers").with(csrf())
                        .param("name", "案内 花子").param("phone", "").param("memberNumber", 会員)
                        .param("guidance", "可"))
                .andExpect(redirectedUrlPattern("/customers/new?registered=CST*"));

        assertThat(保存された案内可否(会員)).isTrue();
    }

    @Test
    void 詳細に現在の値が出て変更で切り替わる() throws Exception {
        String 番号 = 顧客を登録する();

        mockMvc.perform(get("/customers/" + 番号))
                .andExpect(content().string(Matchers.containsString("案内：不可")));
        mockMvc.perform(post("/customers/" + 番号 + "/guidance").with(csrf()).param("value", "可")
                        .param("confirmed", "yes"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/customers/" + 番号));
        mockMvc.perform(get("/customers/" + 番号))
                .andExpect(content().string(Matchers.containsString("案内：可")));
    }

    @Test
    void 可にするときは希望の確認が要り_不可にするときは要らない() throws Exception {
        String 番号 = 顧客を登録する();

        mockMvc.perform(get("/customers/" + 番号))
                .andExpect(content().string(Matchers.containsString("name=\"confirmed\"")));
        mockMvc.perform(post("/customers/" + 番号 + "/guidance").with(csrf()).param("value", "可"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/customers/" + 番号))
                .andExpect(content().string(Matchers.containsString("案内：不可")));

        mockMvc.perform(post("/customers/" + 番号 + "/guidance").with(csrf()).param("value", "可")
                        .param("confirmed", "yes"));
        mockMvc.perform(get("/customers/" + 番号))
                .andExpect(content().string(Matchers.not(Matchers.containsString("name=\"confirmed\""))));
        mockMvc.perform(post("/customers/" + 番号 + "/guidance").with(csrf()).param("value", "不可"))
                .andExpect(status().isFound());
        mockMvc.perform(get("/customers/" + 番号))
                .andExpect(content().string(Matchers.containsString("案内：不可")));
    }

    @Test
    void 存在しない顧客の変更は404() throws Exception {
        mockMvc.perform(post("/customers/CST999999/guidance").with(csrf()).param("value", "可")
                        .param("confirmed", "yes"))
                .andExpect(status().isNotFound());
    }

    @Test
    void 変更の監査に氏名は残らない() throws Exception {
        String 番号 = 顧客を登録する();

        mockMvc.perform(post("/customers/" + 番号 + "/guidance").with(csrf()).param("value", "可")
                        .param("confirmed", "yes"));

        Integer 件数 = jdbc.queryForObject(
                "SELECT count(*) FROM \"監査ログデータ\" WHERE \"レコードID\" = ? AND \"備考\" LIKE '%変更 次郎%'",
                Integer.class, 番号);
        assertThat(件数).isZero();
    }

    private String 顧客を登録する() {
        return 登録.登録する(new 顧客名("変更 次郎"), new 顧客識別(null, new 会員番号(新しい会員番号()))).顧客番号().値();
    }

    private boolean 保存された案内可否(String 会員) {
        Boolean 値 = jdbc.queryForObject(
                "SELECT \"案内可否\" FROM \"顧客マスタ\" WHERE \"会員番号\" = ?", Boolean.class, 会員);
        return Boolean.TRUE.equals(値);
    }

    private static String 新しい会員番号() {
        return "M-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
