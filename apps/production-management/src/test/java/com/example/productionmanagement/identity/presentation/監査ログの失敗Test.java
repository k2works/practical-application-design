package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.identity.domain.監査記録リポジトリ;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** 監査ログに書けなくても、ログインは止めない（NFR-A-21）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class 監査ログの失敗Test {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private 監査記録リポジトリ 保管庫;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void 監査ログに書けなくてもログインでき_失敗はログに残る(CapturedOutput 出力) throws Exception {
        doThrow(new DataAccessResourceFailureException("監査ログに書けません")).when(保管庫).記録する(any());

        mvc.perform(formLogin().user("admin").password(ProductionDatabase.ADMIN_PASSWORD))
                .andExpect(authenticated().withUsername("admin"));

        assertThat(出力).contains("ERROR", "監査ログの記録に失敗しました", "event=AUDIT_FAILURE");
    }
}
