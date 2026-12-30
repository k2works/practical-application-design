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
class 技能の画面Test {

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
    void 担当者と技能を用意する() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        技能を登録する("組立 " + 目印).andExpect(status().is3xxRedirection());
    }

    @Tag("US-51-AC1")
    @Test
    void レベルを記録して直せ_単独以上の人数が出る() throws Exception {
        レベル("単独");
        assertThat(画面("/skills")).containsPattern(人数の行(1)).contains("担当 " + 目印);
        レベル("指導付き");
        assertThat(画面("/skills")).containsPattern(人数の行(0));
        技能を登録する("組立 " + 目印).andExpect(status().isUnprocessableContent());
    }

    @Tag("US-51-AC2")
    @Test
    void 作業標準は直しても前の版が残り_古い版からの登録は断る() throws Exception {
        標準("0", "当たりを確かめる " + 目印).andExpect(status().is3xxRedirection());
        標準("1", "当たりと隙間を確かめる " + 目印).andExpect(status().is3xxRedirection());
        標準("1", "古い画面から " + 目印).andExpect(status().isUnprocessableContent());

        assertThat(画面("/skills/" + 技能()))
                .contains("当たりを確かめる " + 目印, "当たりと隙間を確かめる " + 目印)
                .doesNotContain("古い画面から");
    }

    @Test
    void 止めた担当者は人数に数えず_改行は一文字と数え_断った後の押し直しは通さない() throws Exception {
        レベル("単独");
        標準("0", "版一 " + 目印).andExpect(status().is3xxRedirection());
        標準("1", "あ\r\n".repeat(900) + 目印).andExpect(status().is3xxRedirection());
        assertThat(標準("1", "古い下書き").andExpect(status().isUnprocessableContent())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8))
                .contains("name=\"version\" value=\"1\"");

        jdbcTemplate.update("""
                UPDATE "担当者マスタ" SET "適用停止日" = DATE '2000-01-01' WHERE "担当者コード" = ?""", "WK-" + 目印);
        assertThat(画面("/skills")).containsPattern(人数の行(0));
    }

    @Test
    void ない技能や担当者や欠けた項目は断る() throws Exception {
        mvc.perform(post("/skills/999999/standard").with(csrf()).param("version", "0").param("text", "x"))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(post("/skills/levels").with(csrf()).param("skill", "999999").param("worker", "WK-" + 目印)
                .param("level", "単独")).andExpect(status().isUnprocessableContent());
        mvc.perform(post("/skills/levels").with(csrf()).param("skill", String.valueOf(技能()))
                .param("worker", "ZZZ").param("level", "単独")).andExpect(status().isUnprocessableContent());
        mvc.perform(post("/skills/levels").with(csrf())).andExpect(status().isUnprocessableContent());
    }

    private String 人数の行(int 人数) {
        return "組立 " + 目印 + "</a></td>\\s*<td>" + 人数 + "</td>";
    }

    private int 技能() {
        return Objects.requireNonNull(jdbcTemplate.queryForObject("""
                SELECT "技能ID" FROM "技能マスタ" WHERE "技能名" = ?""", Integer.class, "組立 " + 目印));
    }

    private ResultActions 技能を登録する(String 名前) throws Exception {
        return mvc.perform(post("/skills").with(csrf()).param("name", 名前));
    }

    private void レベル(String レベル) throws Exception {
        mvc.perform(post("/skills/levels").with(csrf()).param("skill", String.valueOf(技能()))
                        .param("worker", "WK-" + 目印).param("level", レベル))
                .andExpect(status().is3xxRedirection());
    }

    private ResultActions 標準(String 版, String 本文) throws Exception {
        return mvc.perform(post("/skills/" + 技能() + "/standard").with(csrf())
                .param("version", 版).param("text", 本文));
    }

    private String 画面(String path) throws Exception {
        return mvc.perform(get(path)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }
}
