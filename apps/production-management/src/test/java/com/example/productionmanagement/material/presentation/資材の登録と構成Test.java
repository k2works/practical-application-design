package com.example.productionmanagement.material.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 資材の登録と、製品の資材の構成（US-43）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "資材課")
class 資材の登録と構成Test {

    /** DB は共有なので、テストごとに別の名前を使う。 */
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
    void 製品と工程を用意する() {
        jdbcTemplate.update("""
                INSERT INTO "品目マスタ" (
                  "品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "作成者", "更新者")
                VALUES (?, '鍋', '製品', 'プレス加工製品', 'アルミ', 'PCS', 'test', 'test')""", 製品());
        jdbcTemplate.update("""
                INSERT INTO "工程表" ("品目コード", "工順", "工程コード", "作成者", "更新者")
                VALUES (?, 1, 'PRESS', 'test', 'test')""", 製品());
    }

    @Tag("US-43-AC1")
    @Test
    void 資材を登録すると_コードが付いて一覧に出る() throws Exception {
        登録する("アルミ板 " + 目印, "3").andExpect(redirectedUrl("/materials"));

        String 資材 = 資材コード("アルミ板 " + 目印);
        assertThat(資材).startsWith("MAT-");
        assertThat(画面("/materials")).contains(資材, "アルミ板 " + 目印, "kg", "3 日", "北陸アルミ");
    }

    @ParameterizedTest
    @CsvSource({"'', 3, 資材名を入力してください", "板, x, 調達日数は 0 から 365 までで入力してください",
            "板, 366, 調達日数は 0 から 365 までで入力してください"})
    void 誤りがあると登録せず_理由を示す(String 名称, String 日数, String 理由) throws Exception {
        登録する(名称, 日数).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)));
    }

    @Tag("US-43-AC2")
    @Test
    void 製品の工程に資材を足して外せて_どちらも履歴に残る() throws Exception {
        登録する("板 " + 目印, "0");
        String 資材 = 資材コード("板 " + 目印);
        String 場所 = "/materials/structures?product=" + 製品();

        足す("PRESS", 資材, "0.25").andExpect(redirectedUrl(場所));
        assertThat(画面(場所)).contains("プレス加工", 資材 + " 板 " + 目印, "0.25 kg");
        足す("PRESS", 資材, "1").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("同じ工程と資材は、すでに登録されています")));
        足す("FINISH", 資材, "1").andExpect(status().isUnprocessableContent());

        mvc.perform(post("/materials/structures/" + 製品() + "/remove").with(csrf())
                .param("process", "PRESS").param("material", 資材)).andExpect(redirectedUrl(場所));

        assertThat(画面(場所)).contains("登録した資材は、まだありません");
        assertThat(jdbcTemplate.queryForList("""
                SELECT CAST("操作種別" AS VARCHAR) FROM "変更履歴データ"
                WHERE "テーブル名" = '部品構成表' AND "レコードID" = ? ORDER BY "ID"
                """, String.class, 製品() + "/PRESS/" + 資材)).containsExactly("INSERT", "DELETE");
    }

    @Tag("US-43-AC4")
    @ParameterizedTest
    @CsvSource({"生産管理課, 200", "資材課, 200", "営業, 403", "製造課, 403"})
    void 生産管理課と資材課が使える(String 役割, int 応答) throws Exception {
        mvc.perform(get("/materials").with(
                        org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("u").roles(役割)))
                .andExpect(status().is(応答));
    }

    private String 製品() {
        return "M-" + 目印;
    }

    private String 資材コード(String 名称) {
        return jdbcTemplate.queryForObject("SELECT \"品目コード\" FROM \"品目マスタ\" WHERE \"品名\" = ?",
                String.class, 名称);
    }

    private ResultActions 登録する(String 名称, String 日数) throws Exception {
        return mvc.perform(post("/materials").with(csrf()).param("name", 名称).param("kind", "材料")
                .param("unit", "KG").param("leadDays", 日数).param("supplier", "北陸アルミ"));
    }

    private ResultActions 足す(String 工程, String 資材, String 量) throws Exception {
        return mvc.perform(post("/materials/structures/" + 製品()).with(csrf()).param("process", 工程)
                .param("material", 資材).param("quantity", 量));
    }

    private String 画面(String 場所) throws Exception {
        return mvc.perform(get(場所)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }
}
