package com.example.productionmanagement.skill.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.確定したロットの用意;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Objects;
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
@WithMockUser(username = "admin", roles = "金型製作課")
class OJTの画面Test {

    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private final String 若手 = "WK-" + 目印;
    private final String 指導者 = "T-" + 目印;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 担当者と技能と受け持つ案件を用意して計画を作る() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        jdbcTemplate.update("""
                INSERT INTO "担当者マスタ" ("担当者コード", "担当者名", "部門コード", "作成者", "更新者")
                SELECT ?, ?, "部門コード", 'test', 'test' FROM "担当者マスタ" WHERE "担当者コード" = ?""",
                指導者, "指導 " + 目印, 若手);
        jdbcTemplate.update("""
                INSERT INTO "金型製作案件データ" ("案件番号", "取引先コード", "製品名", "デザイン図", "受領日", "希望納期",
                                              "作成者", "更新者")
                VALUES (?, ?, ?, 'D-1', DATE '2026-01-10', DATE '2039-03-01', 'test', 'test')""",
                "DC-" + 目印, 目印, "新型 " + 目印);
        jdbcTemplate.update("""
                INSERT INTO "案件工程データ" ("案件番号", "工程", "担当者コード", "作成者", "更新者")
                VALUES (?, '仕上', ?, 'test', 'test')""", "DC-" + 目印, 若手);
        jdbcTemplate.update("""
                INSERT INTO "技能マスタ" ("技能名", "作成者", "更新者") VALUES (?, 'test', 'test')""", "仕上 " + 目印);
        計画を作る(指導者, "2026-12-31").andExpect(status().is3xxRedirection());
    }

    @Tag("US-52-AC1")
    @Test
    void 計画を作り_取り消せる() throws Exception {
        assertThat(画面("/ojt")).contains("担当 " + 目印, "指導 " + 目印, "仕上 " + 目印, "単独");
        計画を作る(若手, "2026-12-31").andExpect(status().isUnprocessableContent());
        計画を作る(指導者, "2025-12-31").andExpect(status().isUnprocessableContent());

        mvc.perform(post("/ojt/" + 計画() + "/cancel").with(csrf())).andExpect(status().is3xxRedirection());
        assertThat(画面("/ojt")).doesNotContain("仕上 " + 目印 + "</a>");
    }

    @Tag("US-52-AC2")
    @Test
    void 受け持つ案件の工程を結び付けて実績を記録し_取り消せる() throws Exception {
        assertThat(画面("/ojt/" + 計画())).contains("DC-" + 目印 + "/仕上");
        実績("2026-03-02", "面の当たりを見た " + 目印, "DC-" + 目印 + "/仕上").andExpect(status().is3xxRedirection());
        実績("2039-01-01", "未来 " + 目印, "").andExpect(status().isUnprocessableContent());
        実績("2026-03-02", "受け持たない " + 目印, "DC-" + 目印 + "/組立").andExpect(status().isUnprocessableContent());
        assertThat(画面("/ojt/" + 計画())).contains("面の当たりを見た " + 目印).doesNotContain("未来 ", "受け持たない ");

        Integer 番号 = jdbcTemplate.queryForObject("""
                SELECT "ID" FROM "OJT実績データ" WHERE "内容" = ?""", Integer.class, "面の当たりを見た " + 目印);
        mvc.perform(post("/ojt/" + 計画() + "/records/" + 番号 + "/cancel").with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(画面("/ojt/" + 計画())).doesNotContain("面の当たりを見た " + 目印);
    }

    @Test
    void 実績がある計画は取り消さず_断っても入力は残り_ないものは断る() throws Exception {
        実績("2026-03-02", "一回目 " + 目印, "").andExpect(status().is3xxRedirection());
        mvc.perform(post("/ojt/" + 計画() + "/cancel").with(csrf())).andExpect(status().isUnprocessableContent());

        assertThat(実績("2039-01-01", "書きかけ " + 目印, "").andExpect(status().isUnprocessableContent())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8))
                .contains("書きかけ " + 目印, "2039-01-01");
        assertThat(計画を作る("T-none", "2026-12-31").andExpect(status().isUnprocessableContent())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8))
                .contains("value=\"2026-01-05\"");
        mvc.perform(post("/ojt").with(csrf())).andExpect(status().isUnprocessableContent());
        mvc.perform(post("/ojt/999999/records").with(csrf()).param("request", UUID.randomUUID().toString()))
                .andExpect(status().isUnprocessableContent());
    }

    private int 計画() {
        return Objects.requireNonNull(jdbcTemplate.queryForObject("""
                SELECT "OJT番号" FROM "OJT計画データ" WHERE "担当者コード" = ?""", Integer.class, 若手));
    }

    private ResultActions 計画を作る(String 指導する人, String 終了) throws Exception {
        String 技能 = Objects.requireNonNull(jdbcTemplate.queryForObject("""
                SELECT CAST("技能ID" AS TEXT) FROM "技能マスタ" WHERE "技能名" = ?""", String.class, "仕上 " + 目印));
        return mvc.perform(post("/ojt").with(csrf()).param("request", UUID.randomUUID().toString())
                .param("worker", 若手).param("trainer", 指導する人).param("skill", 技能).param("level", "単独")
                .param("from", "2026-01-05").param("to", 終了));
    }

    private ResultActions 実績(String 日, String 内容, String 工程) throws Exception {
        return mvc.perform(post("/ojt/" + 計画() + "/records").with(csrf())
                .param("request", UUID.randomUUID().toString()).param("date", 日).param("text", 内容)
                .param("step", 工程));
    }

    private String 画面(String path) throws Exception {
        return mvc.perform(get(path)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }
}
