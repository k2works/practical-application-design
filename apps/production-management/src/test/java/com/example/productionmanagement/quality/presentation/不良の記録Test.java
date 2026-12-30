package com.example.productionmanagement.quality.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.確定したロットの用意;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = {"品質管理課"})
class 不良の記録Test {

    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);

    private String 検査番号;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 不合格が3個の検査を用意する() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, "LT-" + 目印);
        mvc.perform(post("/production-lots/LT-" + 目印 + "/inspection").with(csrf())
                        .param("request", UUID.randomUUID().toString()).param("passed", "97").param("failed", "3")
                        .param("inspector", "WK-" + 目印))
                .andExpect(status().is3xxRedirection());
        検査番号 = jdbcTemplate.queryForObject(
                "SELECT \"工程検査番号\" FROM \"工程検査データ\" WHERE \"作業指示番号\" = ?", String.class, "LT-" + 目印);
    }

    @Tag("US-53-AC1")
    @Test
    void 不合格数の範囲で不良を記録でき_超える数は断る() throws Exception {
        記録("2").andExpect(status().is3xxRedirection());
        記録("2").andExpect(status().isUnprocessableContent());
        記録("1").andExpect(status().is3xxRedirection());
    }

    @Tag("US-53-AC2")
    @Test
    void 製品と工程と原因ごとの数量が出る() throws Exception {
        記録("2").andExpect(status().is3xxRedirection());
        記録("1").andExpect(status().is3xxRedirection());

        assertThat(mvc.perform(get("/defects")).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8)).contains("製品 " + 目印, "加工", "傷 " + 目印)
                .containsPattern("<td>製品 " + 目印 + "（" + 目印 + "）</td>\\s*<td>プレス加工</td>\\s*<td>加工</td>\\s*<td>3</td>");
    }

    private ResultActions 記録(String 数) throws Exception {
        return mvc.perform(post("/defects").with(csrf()).param("request", UUID.randomUUID().toString())
                .param("inspection", 検査番号).param("process", "PRESS")
                .param("cause", "加工").param("description", "傷 " + 目印).param("quantity", 数));
    }
}
