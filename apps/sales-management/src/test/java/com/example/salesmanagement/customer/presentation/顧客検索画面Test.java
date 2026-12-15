package com.example.salesmanagement.customer.presentation;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** 顧客検索（S-04）。候補を氏名・会員番号・最終来店日で区別して示し、いなければ未登録と示す（US-08）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class 顧客検索画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void 検索の入力欄がある() throws Exception {
        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("探す")))
                .andExpect(content().string(Matchers.containsString("顧客を登録する")));
    }

    @Test
    void 候補を氏名と会員番号と最終来店日で示す() throws Exception {
        String 会員 = "M-" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/customers").with(csrf()).param("name", "画面 検索").param("phone", "")
                .param("memberNumber", 会員));

        mockMvc.perform(get("/customers").param("q", 会員))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("画面 検索")))
                .andExpect(content().string(Matchers.containsString(会員)))
                .andExpect(content().string(Matchers.containsString("最終来店日")));
    }

    @Test
    void 候補がなければ未登録と示す() throws Exception {
        mockMvc.perform(get("/customers").param("q", "いない" + UUID.randomUUID()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("未登録")))
                .andExpect(content().string(Matchers.containsString("顧客を登録する")));
    }
}
