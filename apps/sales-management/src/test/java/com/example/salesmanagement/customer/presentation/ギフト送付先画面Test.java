package com.example.salesmanagement.customer.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** ギフト送付先の画面（US-10）。一覧し、足し、直し、無効にする。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class ギフト送付先画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 顧客の登録 登録;

    @Test
    void 送付先がなければ案内を出す() throws Exception {
        String 番号 = 顧客を登録する();

        mockMvc.perform(get("/customers/" + 番号 + "/gifts"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("ギフト送付先はまだありません")));
    }

    @Test
    void 足すと一覧に出て詳細の件数が増える() throws Exception {
        String 番号 = 顧客を登録する();

        mockMvc.perform(足す(番号, "山田 花子", "東京都千代田区1-1", "03-1234-5678"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/customers/" + 番号 + "/gifts"));

        mockMvc.perform(get("/customers/" + 番号 + "/gifts"))
                .andExpect(content().string(Matchers.containsString("山田 花子")))
                .andExpect(content().string(Matchers.containsString("東京都千代田区1-1")));
        mockMvc.perform(get("/customers/" + 番号))
                .andExpect(content().string(Matchers.containsString("ギフト送付先（1 件）")));
    }

    @Test
    void 入力の誤りは入力を残して同じ画面に戻す() throws Exception {
        String 番号 = 顧客を登録する();

        mockMvc.perform(足す(番号, "山田 花子", "", "03-1234-5678"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("住所を 200 文字以内で入力してください")))
                .andExpect(content().string(Matchers.containsString("山田 花子")));
    }

    @Test
    void 直すときの誤りは直そうとした行に戻し_足す欄には入れない() throws Exception {
        String 番号 = 顧客を登録する();
        mockMvc.perform(足す(番号, "旧 宛名", "旧住所", "0312345678"));

        String 画面 = mockMvc.perform(post("/customers/" + 番号 + "/gifts/1").with(csrf())
                        .param("name", "直しかけ 宛名").param("address", "").param("phone", "0312345678"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("住所を 200 文字以内で入力してください")))
                .andReturn().getResponse().getContentAsString();

        // 直しかけの宛名は、直そうとした行の欄に 1 回だけ出る（足す欄には入らない）
        assertThat(画面.split("value=\"直しかけ 宛名\"", -1).length - 1).isEqualTo(1);
    }

    @Test
    void 氏名と有効な件数を出す() throws Exception {
        String 番号 = 顧客を登録する();
        mockMvc.perform(足す(番号, "山田 花子", "東京都", "0312345678"));

        mockMvc.perform(get("/customers/" + 番号 + "/gifts"))
                .andExpect(content().string(Matchers.containsString("送付先 画面 様")))
                .andExpect(content().string(Matchers.containsString("有効な送付先：<span>1</span> 件 / <span>10</span> 件まで")));
    }

    @Test
    void 使わなくした送付先は一覧にあり_戻せる_上限なら戻せない() throws Exception {
        String 番号 = 顧客を登録する();
        mockMvc.perform(足す(番号, "旧 宛名", "旧住所", "0312345678"));
        mockMvc.perform(post("/customers/" + 番号 + "/gifts/1/disable").with(csrf()));

        mockMvc.perform(get("/customers/" + 番号 + "/gifts"))
                .andExpect(content().string(Matchers.containsString("使わなくした送付先")))
                .andExpect(content().string(Matchers.containsString("旧 宛名（旧住所）")));
        mockMvc.perform(post("/customers/" + 番号 + "/gifts/1/enable").with(csrf()))
                .andExpect(redirectedUrl("/customers/" + 番号 + "/gifts"));
        mockMvc.perform(get("/customers/" + 番号 + "/gifts"))
                .andExpect(content().string(Matchers.not(Matchers.containsString("使わなくした送付先"))));

        // 有効が 10 件のときは戻せない
        mockMvc.perform(post("/customers/" + 番号 + "/gifts/1/disable").with(csrf()));
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(足す(番号, "宛名" + i, "住所" + i, "0312345678"));
        }
        mockMvc.perform(post("/customers/" + 番号 + "/gifts/1/enable").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("ギフト送付先は 10 件までです")));
    }

    @Test
    void 直すと内容が変わり無効にすると一覧から消える() throws Exception {
        String 番号 = 顧客を登録する();
        mockMvc.perform(足す(番号, "旧 宛名", "旧住所", "0312345678"));

        mockMvc.perform(post("/customers/" + 番号 + "/gifts/1").with(csrf())
                        .param("name", "新 宛名").param("address", "新住所").param("phone", "0312345678"))
                .andExpect(redirectedUrl("/customers/" + 番号 + "/gifts"));
        mockMvc.perform(get("/customers/" + 番号 + "/gifts"))
                .andExpect(content().string(Matchers.containsString("新 宛名")));

        mockMvc.perform(post("/customers/" + 番号 + "/gifts/1/disable").with(csrf()))
                .andExpect(redirectedUrl("/customers/" + 番号 + "/gifts"));
        mockMvc.perform(get("/customers/" + 番号 + "/gifts"))
                .andExpect(content().string(Matchers.not(Matchers.containsString("value=\"新 宛名\""))))
                .andExpect(content().string(Matchers.containsString("使わなくした送付先")));
    }

    @Test
    void 十一件目は断る() throws Exception {
        String 番号 = 顧客を登録する();
        for (int i = 1; i <= 10; i++) {
            mockMvc.perform(足す(番号, "宛名" + i, "住所" + i, "0312345678"));
        }

        mockMvc.perform(足す(番号, "十一", "住所", "0312345678"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("10 件まで")));
    }

    @Test
    void 存在しない顧客は404() throws Exception {
        mockMvc.perform(get("/customers/CST999999/gifts")).andExpect(status().isNotFound());
        mockMvc.perform(足す("CST999999", "宛名", "住所", "0312345678")).andExpect(status().isNotFound());
    }

    private String 顧客を登録する() {
        return 登録.登録する(new 顧客名("送付先 画面"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号().値();
    }

    private static MockHttpServletRequestBuilder 足す(String 番号, String 宛名, String 住所, String 電話) {
        return post("/customers/" + 番号 + "/gifts").with(csrf())
                .param("name", 宛名).param("address", 住所).param("phone", 電話);
    }
}
