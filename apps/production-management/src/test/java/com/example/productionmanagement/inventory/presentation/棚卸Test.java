package com.example.productionmanagement.inventory.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.出荷待ちの用意;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;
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

/** 棚卸を始めて、差異を理由付きで確定する（US-28）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "planner", roles = "生産管理課")
class 棚卸Test {

    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void 差異を示し_理由を入れて確定すると在庫が変わり_引当が超えれば見直しを促す() throws Exception {
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, 目印);
        jdbcTemplate.update("""
                UPDATE "棚卸データ" SET "ステータス" = '確定' WHERE "ステータス" <> '確定'""");
        String 場所 = Objects.requireNonNull(mvc.perform(post("/stocktakings").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl());
        String 番号 = URLDecoder.decode(場所.substring(場所.lastIndexOf('/') + 1), StandardCharsets.UTF_8);
        String 画面の場所 = "/stocktakings/" + 番号;
        mvc.perform(post("/stocktakings").with(csrf())).andExpect(status().isUnprocessableContent());

        入力する(画面の場所, "0", "90", "", "save").andExpect(status().is3xxRedirection());
        assertThat(画面(画面の場所)).contains("-10</td>", "引当が実在庫を超えています");
        assertThat(在庫数()).isEqualTo(100);
        入力する(画面の場所, "0", "90", "破損", "save").andExpect(status().isUnprocessableContent());

        jdbcTemplate.update("""
                UPDATE "棚卸明細データ" SET "帳簿数量" = GREATEST("帳簿数量", 0), "実棚数量" = GREATEST("帳簿数量", 0)
                WHERE "棚卸番号" = ? AND "品目コード" <> ?""",
                番号, 目印);
        入力する(画面の場所, "1", "90", "", "confirm").andExpect(status().isUnprocessableContent());
        入力する(画面の場所, "1", "90", "破損, 廃棄した", "confirm").andExpect(status().is3xxRedirection());

        assertThat(在庫数()).isEqualTo(90);
        assertThat(jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "調整数"::int, "理由") FROM "在庫調整データ" WHERE "品目コード" = ?""",
                String.class, 目印)).containsExactly("-10 破損, 廃棄した");
        入力する(画面の場所, "2", "80", "再", "confirm").andExpect(status().isUnprocessableContent());
        assertThat(画面("/stocktakings")).contains(番号);
    }

    private ResultActions 入力する(
            String 場所, String 版, String 実数, String 理由, String 操作) throws Exception {
        return mvc.perform(post(場所).with(csrf()).param("version", 版).param("product", 目印)
                .param("counted", 実数).param("reason", 理由).param("action", 操作));
    }

    private int 在庫数() {
        return jdbcTemplate.queryForList("""
                SELECT CAST("在庫数量" AS INTEGER) FROM "在庫残高" WHERE "品目コード" = ?""", Integer.class, 目印)
                .getFirst();
    }

    private String 画面(String 場所) throws Exception {
        return mvc.perform(get(場所)).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
    }
}
