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
import com.example.productionmanagement.database.確定したロットの用意;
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

/** 資材の所要と計画発注（US-44）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "資材課")
class 資材の所要と発注Test {

    /** DB は共有なので、テストごとに別の名前を使う。 */
    private final String 目印 = "R" + UUID.randomUUID().toString().substring(0, 7);
    private final String 資材 = "M-" + 目印;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    /** 100 個のロットのプレス工程で、1 個あたり 0.25 kg の板を使う。 */
    @BeforeEach
    void ロットと資材を用意する() {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 6, 6));
        jdbcTemplate.update("""
                INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "単位コード", "作成者", "更新者")
                VALUES (?, ?, '材料', 'KG', 'test', 'test')""", 資材, "板 " + 目印);
        jdbcTemplate.update("""
                INSERT INTO "資材マスタ" ("品目コード", "調達日数", "仕入先名", "作成者", "更新者")
                VALUES (?, 5, '北陸アルミ', 'test', 'test')""", 資材);
        jdbcTemplate.update("""
                INSERT INTO "部品構成表" ("品目コード", "工程コード", "資材品目コード", "使用量", "作成者", "更新者")
                VALUES (?, 'PRESS', ?, 0.25, 'test', 'test')""", 目印, 資材);
    }

    @Tag("US-44-AC1")
    @Test
    void 指示済のロットの残りから_週ごとの所要と不足が出て_発注すると発注残になる() throws Exception {
        assertThat(画面("/materials/requirements")).contains("板 " + 目印, "2039-06-06", 不足の発注());

        発注する("25", "2039-06-01", UUID.randomUUID()).andExpect(redirectedUrl("/materials/orders"));

        assertThat(画面("/materials/requirements")).contains("発注残 25 kg").doesNotContain(不足の発注());
    }

    @Tag("US-44-AC3")
    @Tag("US-44-AC4")
    @Test
    void 発注には番号が付き_発注書を出せて_取り消せる() throws Exception {
        UUID 要求 = UUID.randomUUID();
        発注する("25", "", 要求);
        発注する("25", "", 要求);

        String 番号 = jdbcTemplate.queryForObject(
                "SELECT \"発注番号\" FROM \"資材発注データ\" WHERE \"資材品目コード\" = ?", String.class, 資材);
        assertThat(番号).startsWith("PO-");
        assertThat(jdbcTemplate.queryForObject("""
                SELECT "納期" - "発注日" FROM "資材発注データ" WHERE "発注番号" = ?""", Integer.class, 番号))
                .isEqualTo(5);
        assertThat(画面("/materials/orders/" + 番号 + "/print")).contains("北陸アルミ 御中", 番号, "25 kg");

        取り消す(番号, 1).andExpect(redirectedUrl("/materials/orders"));
        取り消す(番号, 1).andExpect(status().isConflict());

        assertThat(画面("/materials/requirements")).contains(不足の発注());
    }

    @Test
    void 納期が過去や数量の誤りは断る() throws Exception {
        発注する("0", "", UUID.randomUUID()).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("発注数量は、0 より大きい数")));
        発注する("1", "2020-01-01", UUID.randomUUID()).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("納期は、発注日より後の日を入力してください")));
    }

    /** この資材の、不足の数を入れた発注へのリンク。 */
    private String 不足の発注() {
        return "material=" + 資材 + "&amp;quantity=25";
    }

    private ResultActions 発注する(String 数量, String 納期, UUID 要求) throws Exception {
        return mvc.perform(post("/materials/orders").with(csrf()).param("material", 資材).param("quantity", 数量)
                .param("due", 納期).param("requestId", 要求.toString()));
    }

    private ResultActions 取り消す(String 番号, int 版) throws Exception {
        return mvc.perform(post("/materials/orders/" + 番号 + "/cancel").with(csrf())
                .param("version", String.valueOf(版)));
    }

    private String 画面(String 場所) throws Exception {
        return mvc.perform(get(場所)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }
}
