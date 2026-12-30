package com.example.productionmanagement.diemaking.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.受注の用意;
import java.nio.charset.StandardCharsets;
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
@WithMockUser(username = "admin", roles = {"営業", "設計課", "金型製作課", "品質管理課", "生産管理課"})
class 金型製作の画面Test {

    /** DB は共有なので、テストごとに別の名前を使う。 */
    private final String 目印 = "M" + UUID.randomUUID().toString().substring(0, 7);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String 案件;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 案件を受け付ける() throws Exception {
        受注の用意.製品と受注(jdbcTemplate, 目印, "製品 " + 目印, "2039-04-01");
        jdbcTemplate.update("""
                INSERT INTO "担当者マスタ" ("担当者コード", "担当者名", "部門コード", "作成者", "更新者")
                SELECT ?, ?, "部門コード", 'test', 'test' FROM "部門マスタ" LIMIT 1""", "WK-" + 目印, "担当 " + 目印);
        String 発注元 = jdbcTemplate.queryForObject(
                "SELECT \"取引先コード\" FROM \"受注データ\" WHERE \"受注番号\" = ?", String.class, "SO-" + 目印);
        String 行き先 = Objects.requireNonNull(mvc.perform(post("/die-cases").with(csrf())
                        .param("customer", 発注元).param("product", "新製品 " + 目印).param("drawing", "DZ-" + 目印)
                        .param("received", "2020-01-06").param("due", "2039-04-01"))
                .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl());
        案件 = 行き先.substring(行き先.lastIndexOf('/') + 1);
    }

    @Tag("US-46-AC1")
    @Tag("US-47-AC2")
    @Tag("US-48-AC1")
    @Tag("US-49-AC2")
    @Test
    void 受付から量産移行まで進め_工程の遅れと記録と製作期間が見える() throws Exception {
        仕様を確定して遅れを確かめる();
        設計から仕上まで終える();
        送る("/changes", 8, "date", "2020-01-21", "content", "取っ手を追加 " + 目印, "source", "発注元",
                "process", "仕上", "days", "3").andExpect(status().is3xxRedirection());
        送る("/trial", 9, "approved", "true", "date", "2020-01-26", "content", "寸法を確認")
                .andExpect(status().is3xxRedirection());
        送る("/die", 10, "name", "型 " + 目印, "storage", "棚 A").andExpect(status().is3xxRedirection());
        送る("/production", 11, "product", 目印).andExpect(status().isUnprocessableContent());
        jdbcTemplate.update("""
                UPDATE "工程表" SET "金型コード" = (SELECT "金型コード" FROM "金型マスタ" WHERE "金型名" = ?)
                WHERE "品目コード" = ? AND "工程コード" = 'PRESS'""", "型 " + 目印, 目印);
        送る("/production", 11, "product", 目印).andExpect(status().is3xxRedirection());

        assertThat(画面("/die-cases/" + 案件)).contains("完了", "板厚 " + 目印, "取っ手を追加 " + 目印, "DIE-");
        assertThat(画面("/die-cases")).contains("20 日");
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"金型マスタ\" WHERE \"金型名\" = ?",
                Integer.class, "型 " + 目印)).isOne();
    }

    private void 仕様を確定して遅れを確かめる() throws Exception {
        assertThat(画面("/die-cases")).contains("新製品 " + 目印, 案件);
        送る("/specification-start", 1).andExpect(status().is3xxRedirection());
        送る("/specification", 2, "date", "2020-01-08", "content", "板厚 " + 目印).andExpect(status().is3xxRedirection());
        送る("/plans/設計", 3, "date", "2020-01-10", "worker", "WK-" + 目印).andExpect(status().is3xxRedirection());
        assertThat(画面("/die-cases")).contains("遅れ（2020-01-10）");
        // 古い版の画面からの操作は断る。
        送る("/design-result", 3, "date", "2020-01-14", "worker", "WK-" + 目印).andExpect(status().isConflict());
    }

    private void 設計から仕上まで終える() throws Exception {
        実績("/design-result", 4);
        実績("/results/部品加工", 5);
        実績("/results/組立", 6);
        実績("/results/仕上", 7);
    }

    private void 実績(String 場所, int 版) throws Exception {
        送る(場所, 版, "date", "2020-01-20", "worker", "WK-" + 目印).andExpect(status().is3xxRedirection());
    }

    @Tag("US-50-AC1")
    @Test
    void 試作を承認した案件の製作期間が_指標の画面に出る() throws Exception {
        仕様を確定して遅れを確かめる();
        設計から仕上まで終える();
        送る("/trial", 8, "approved", "true", "date", "2020-01-26", "content", "寸法を確認")
                .andExpect(status().is3xxRedirection());

        assertThat(画面("/indicators?unit=month&date=2020-01-31")).contains("金型製作期間", "新製品 " + 目印, "20 日");
    }

    @Tag("US-46-AC2")
    @Test
    void 希望納期が受領日より前なら_受け付けない() throws Exception {
        mvc.perform(post("/die-cases").with(csrf()).param("customer", "none").param("product", "x")
                        .param("drawing", "y").param("received", "2039-04-02").param("due", "2039-04-01"))
                .andExpect(status().isUnprocessableContent());
    }

    private ResultActions 送る(String 場所, int 版, String... 値) throws Exception {
        var 依頼 = post("/die-cases/" + 案件 + 場所).with(csrf()).param("version", String.valueOf(版));
        for (int i = 0; i < 値.length; i += 2) {
            依頼.param(値[i], 値[i + 1]);
        }
        return mvc.perform(依頼);
    }

    private String 画面(String 場所) throws Exception {
        return mvc.perform(get(場所)).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
    }
}
