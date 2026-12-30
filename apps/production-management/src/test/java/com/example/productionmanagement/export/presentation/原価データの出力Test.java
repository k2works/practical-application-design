package com.example.productionmanagement.export.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.確定したロットの用意;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;
import org.hamcrest.Matchers;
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

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = {"営業", "品質管理課"})
class 原価データの出力Test {

    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 検査済のロットを用意する() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, "LT-" + 目印);
        mvc.perform(post("/production-lots/LT-" + 目印 + "/inspection").with(csrf())
                        .param("request", UUID.randomUUID().toString()).param("passed", "100")
                        .param("inspector", "WK-" + 目印))
                .andExpect(status().is3xxRedirection());
    }

    @Tag("US-54-AC1")
    @Test
    void 工程実績と製品在庫と資材の受払を_CSVで出力し_監査ログに残る() throws Exception {
        assertThat(出力("results")).contains("LT-" + 目印, "プレス加工", "担当 " + 目印);
        assertThat(出力("products")).contains("製品 " + 目印 + ",100");
        assertThat(出力("materials")).startsWith("﻿日付,区分,");
        assertThat(jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM "監査ログデータ" WHERE "テーブル名" = 'エクスポート'""", Integer.class))
                .isGreaterThanOrEqualTo(3);
    }

    @Test
    void 開始日が終了日より後なら出力しない() throws Exception {
        mvc.perform(post("/exports").with(csrf()).param("kind", "results")
                        .param("from", "2039-02-02").param("to", "2039-02-01"))
                .andExpect(status().isUnprocessableContent());
    }

    private String 出力(String 種類) throws Exception {
        return mvc.perform(post("/exports").with(csrf()).param("kind", 種類)
                        .param("from", "2000-01-01").param("to", "2099-12-31"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", Matchers.containsString("attachment")))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }
}
