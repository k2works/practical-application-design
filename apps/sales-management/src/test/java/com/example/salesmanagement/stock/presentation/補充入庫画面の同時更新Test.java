package com.example.salesmanagement.stock.presentation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.stock.application.完成入庫の入力;
import com.example.salesmanagement.stock.application.完成入庫の記録;
import com.example.salesmanagement.stock.domain.同時の更新;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** 同じ原料ロットを同時に使った負けた側に、500 ではなく「もう一度お試しください」を出す（US-31。ADR-019）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 補充入庫画面の同時更新Test {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private 完成入庫の記録 完成入庫記録;

    @Test
    void US31_同時の更新に負けたら_もう一度お試しくださいを出す() throws Exception {
        when(完成入庫記録.記録する(any(完成入庫の入力.class))).thenThrow(new 同時の更新(new IllegalStateException()));

        mockMvc.perform(post("/stock/productions").with(csrf())
                        .param("product", "PD000001").param("quantity", "3").param("expiry", "2030-05-01")
                        .param("lotNumber", "").param("location", "FACTORY-COLD"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("もう一度お試しください")));
    }
}
