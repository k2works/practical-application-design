package com.example.salesmanagement.customer.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** 顧客登録（S-05）。氏名と電話番号だけで登録でき、同じ電話番号の顧客は候補として示す（US-07）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class 顧客登録画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 入力欄がある() throws Exception {
        mockMvc.perform(get("/customers/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("氏名")))
                .andExpect(content().string(Matchers.containsString("電話番号")))
                .andExpect(content().string(Matchers.containsString("会員番号")))
                .andExpect(content().string(Matchers.containsString("登録する")));
    }

    @Test
    void 氏名と電話番号だけで登録すると顧客番号が表示される() throws Exception {
        mockMvc.perform(登録(" 画面 花子 ", 新しい電話番号(), ""))
                .andExpect(status().isFound())
                .andExpect(redirectedUrlPattern("/customers/new?registered=CST*"));
    }

    @Test
    void 登録の完了を表示する() throws Exception {
        mockMvc.perform(get("/customers/new").param("registered", "CST000123"))
                .andExpect(content().string(Matchers.containsString("登録しました")))
                .andExpect(content().string(Matchers.containsString("CST000123")));
    }

    @Test
    void 入力の誤りは理由を出して入力を残す() throws Exception {
        mockMvc.perform(登録("誤り 太郎", "", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("電話番号か会員番号")))
                .andExpect(content().string(Matchers.containsString("誤り 太郎")));
        mockMvc.perform(登録("誤り 太郎", "123", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("10 桁か 11 桁")));
        mockMvc.perform(登録(" ", 新しい電話番号(), ""))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("氏名")));
    }

    @Test
    void 同じ電話番号の顧客は候補として示し登録しない() throws Exception {
        String 電話 = 新しい電話番号();
        mockMvc.perform(登録("既存 一郎", 電話, ""));
        int 登録の前 = 顧客の件数();

        String 画面 = mockMvc.perform(登録("新規 二郎", 電話, ""))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("同一人物")))
                .andExpect(content().string(Matchers.containsString("既存 一郎")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String 候補の表 = 画面.substring(画面.indexOf("<table"), 画面.indexOf("</table>"));
        assertThat(候補の表).contains(電話.substring(電話.length() - 4)).doesNotContain(電話);

        assertThat(顧客の件数()).isEqualTo(登録の前);
    }

    @Test
    void 候補を表示したら顧客ごとに閲覧を監査に残す() throws Exception {
        String 電話 = 新しい電話番号();
        mockMvc.perform(登録("監査 一郎", 電話, ""));
        int 閲覧の前 = 閲覧の件数();

        mockMvc.perform(登録("監査 二郎", 電話, ""));

        assertThat(閲覧の件数()).isEqualTo(閲覧の前 + 1);
    }

    @Test
    void 別人なら会員番号を入れて登録を続けられる() throws Exception {
        String 電話 = 新しい電話番号();
        mockMvc.perform(登録("既存 一郎", 電話, ""));

        mockMvc.perform(登録("別人 三郎", 電話, "M-" + UUID.randomUUID().toString().substring(0, 8)))
                .andExpect(status().isFound())
                .andExpect(redirectedUrlPattern("/customers/new?registered=CST*"));
    }

    private static MockHttpServletRequestBuilder 登録(String 氏名, String 電話, String 会員) {
        return post("/customers")
                .with(csrf())
                .param("name", 氏名)
                .param("phone", 電話)
                .param("memberNumber", 会員);
    }

    private int 顧客の件数() {
        Integer 件数 = jdbc.queryForObject("SELECT count(*) FROM \"顧客マスタ\"", Integer.class);
        return 件数 == null ? 0 : 件数;
    }

    private int 閲覧の件数() {
        Integer 件数 = jdbc.queryForObject(
                "SELECT count(*) FROM \"監査ログデータ\" WHERE \"テーブル名\" = '顧客マスタ'"
                        + " AND CAST(\"操作\" AS VARCHAR) = '閲覧'",
                Integer.class);
        return 件数 == null ? 0 : 件数;
    }

    private static String 新しい電話番号() {
        return "090" + String.format("%08d", Math.abs(UUID.randomUUID().getLeastSignificantBits()) % 100_000_000L);
    }
}
