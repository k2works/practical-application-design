package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 権限のない要求を拒否したとき、誰が・どの URL に・何を試みたかを監査ログに残す（US-25）。
 * 電話番号のような個人情報がクエリに付くことがあるので、備考には URL のパスだけを書く。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 拒否の記録Test {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 権限のない画面を開くと拒否した記録が残る() throws Exception {
        int 前 = 拒否の件数("staff");

        mvc.perform(get("/users").with(user("staff"))).andExpect(status().isForbidden());

        assertThat(拒否の件数("staff")).isEqualTo(前 + 1);
        assertThat(最新の備考("staff")).contains("GET").contains("/users");
    }

    @Test
    void 備考にクエリを書かない() throws Exception {
        mvc.perform(get("/users").param("q", "09055504321").with(user("staff")))
                .andExpect(status().isForbidden());

        assertThat(最新の備考("staff")).doesNotContain("09055504321").doesNotContain("q=");
    }

    @Test
    void 未ログインの要求は記録しない() throws Exception {
        int 前 = 全体の拒否の件数();

        mvc.perform(get("/users")).andExpect(status().isFound());

        assertThat(全体の拒否の件数()).isEqualTo(前);
    }

    private int 全体の拒否の件数() {
        return 件数("SELECT count(*) FROM \"監査ログデータ\" WHERE CAST(\"操作\" AS VARCHAR) = '拒否'");
    }

    private int 拒否の件数(String ログインID) {
        return 件数("SELECT count(*) FROM \"監査ログデータ\" WHERE \"ログインID\" = '" + ログインID
                + "' AND CAST(\"操作\" AS VARCHAR) = '拒否'");
    }

    private int 件数(String sql) {
        Integer 件数 = jdbc.queryForObject(sql, Integer.class);
        return 件数 == null ? 0 : 件数;
    }

    private String 最新の備考(String ログインID) {
        List<String> 備考 = jdbc.queryForList(
                "SELECT COALESCE(\"備考\", '') FROM \"監査ログデータ\" WHERE \"ログインID\" = ?"
                        + " AND CAST(\"操作\" AS VARCHAR) = '拒否' ORDER BY \"ID\" DESC LIMIT 1",
                String.class, ログインID);
        assertThat(備考).as("拒否の記録").hasSize(1);
        return 備考.get(0);
    }
}
