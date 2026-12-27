package com.example.productionmanagement.inventory.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 導入の時点の製品在庫を、CSV で受け入れる（運用設計 9.1）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "planner", roles = "生産管理課")
class 移行在庫Test {

    private final String 目印 = "MIG-" + UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void 移行用ロットの在庫になり_同じ製品は二度受け入れない() throws Exception {
        製品を用意する(目印);
        mvc.perform(get("/stocks/opening")).andExpect(status().isOk());

        登録する("製品コード,数量\n" + 目印 + ",120\n").andExpect(status().is3xxRedirection());

        assertThat(jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', b."在庫数量"::int, b."未引当数"::int, left(b."作業指示番号", 2), w."ステータス")
                FROM "在庫残高" b JOIN "作業指示データ" w ON w."作業指示番号" = b."作業指示番号"
                WHERE b."品目コード" = ?""", String.class, 目印)).containsExactly("120 120 MG 検査済");
        登録する("製品コード,数量\n" + 目印 + ",5\n").andExpect(status().isUnprocessableContent());
        assertThat(在庫の件数(目印)).isEqualTo(1);
    }

    @Test
    void 誤りのある行が一つでもあれば_何も受け入れない() throws Exception {
        製品を用意する(目印);

        String 画面 = 登録する("製品コード,数量\n" + 目印 + ",10\nNONE-" + 目印 + ",1\n" + 目印 + ",0\n" + 目印 + ",3\n")
                .andExpect(status().isUnprocessableContent())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(画面).contains("登録されていない製品コードです", "数量は、1〜999999", "同じ製品が、ファイルの中にあります");
        assertThat(在庫の件数(目印)).isZero();
        登録する("品番,数\n").andExpect(status().isUnprocessableContent());
        登録する("製品コード,数量\n").andExpect(status().isUnprocessableContent());
    }

    private void 製品を用意する(String コード) {
        jdbcTemplate.update("""
                INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "作成者", "更新者")
                VALUES (?, ?, '製品', 'プレス加工製品', 'アルミ', 'PCS', 'test', 'test')""", コード, コード);
    }

    private ResultActions 登録する(String 内容) throws Exception {
        return mvc.perform(multipart("/stocks/opening")
                .file(new MockMultipartFile("file", "opening.csv", "text/csv", 内容.getBytes(StandardCharsets.UTF_8)))
                .with(csrf()));
    }

    private int 在庫の件数(String コード) {
        return jdbcTemplate.queryForList("""
                SELECT CAST(COUNT(*) AS INTEGER) FROM "在庫情報" WHERE "品目コード" = ?""", Integer.class, コード)
                .getFirst();
    }
}
