package com.example.salesmanagement.stock.presentation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.stock.application.引当の依頼;
import com.example.salesmanagement.stock.application.引当の記録;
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

/** 同時の引当に負けたとき、500 にせず「もう一度お試しください」を出す（US-32。ADR-019）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 引当画面の同時更新Test {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private 引当の記録 引当記録;

    @Test
    void US32_7b_同時の引当に負けたら_もう一度お試しくださいを出す() throws Exception {
        when(引当記録.引当を求める(any(引当の依頼.class))).thenThrow(new 同時の更新(new IllegalStateException()));

        mockMvc.perform(post("/stock/allocations").with(csrf())
                        .param("product", "PD000001").param("quantity", "3")
                        .param("purposeType", "出庫指示").param("purposeNumber", "SHIP-1"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("もう一度お試しください")));
    }
}
