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
import java.time.DayOfWeek;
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

    @Tag("US-44-AC1")
    @Test
    void 過ぎた週に予定したロットの分は_今週の所要にして_発注で足りる() throws Exception {
        jdbcTemplate.update("UPDATE \"作業指示明細データ\" SET \"予定日\" = ? WHERE \"作業指示番号\" = ?",
                LocalDate.of(2020, 1, 6), "LT-" + 目印);
        LocalDate 今週 = LocalDate.now().with(DayOfWeek.MONDAY);
        assertThat(画面("/materials/requirements")).contains(今週.toString(), 不足の発注()).doesNotContain("2020-01-06");

        // 納期を空にすると仕入先の納期の日数で決まり、週の後半に実行すると来週の入荷になるので、今日を指定する。
        発注する("25", LocalDate.now().toString(), UUID.randomUUID());

        assertThat(画面("/materials/requirements")).doesNotContain(不足の発注());
    }

    @Tag("US-44-AC1")
    @WithMockUser(username = "admin", roles = {"製造課", "資材課"})
    @Test
    void 次の工程の所要は_前の工程でできた数で数え_終わった工程は数えない() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO "部品構成表" ("品目コード", "工程コード", "資材品目コード", "使用量", "作成者", "更新者")
                VALUES (?, 'ASM', ?, 1, 'test', 'test')""", 目印, 資材);
        mvc.perform(post("/production-lots/LT-" + 目印 + "/results/1").with(csrf())
                        .param("quantity", "95").param("setup", "30").param("worker", "WK-" + 目印)
                        .param("reason", "材料不足").param("request", UUID.randomUUID().toString()))
                .andExpect(status().is3xxRedirection());
        jdbcTemplate.update("UPDATE \"作業指示明細データ\" SET \"残数続行\" = FALSE WHERE \"作業指示番号\" = ?",
                "LT-" + 目印);

        // プレスは終わったので、残りは組付の 95 個分だけ。払出の 23.75 kg が引かれ、在庫は -23.75 kg。
        String 画面 = 画面("/materials/requirements");
        String この資材 = 画面.substring(画面.indexOf("板 " + 目印));
        assertThat(この資材.substring(0, この資材.indexOf("</section>")))
                .contains("<td>95</td>", "不足の 118.75 kg を発注する").doesNotContain("<td>100</td>", "<td>105</td>");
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

    @Tag("US-45-AC1")
    @Test
    void 入荷を登録すると_発注が進んで在庫が増え_同じ画面からは2度足せない() throws Exception {
        発注する("25", "2039-06-01", UUID.randomUUID());
        String 番号 = 発注番号();

        入荷する(番号, "10", 1).andExpect(redirectedUrl("/materials/orders"));
        入荷する(番号, "10", 1).andExpect(status().isConflict());

        assertThat(画面("/materials/orders")).contains("一部入荷（10 kg）");
        assertThat(画面("/materials/requirements")).contains("在庫 10 kg、発注残 15 kg");

        入荷する(番号, "15", 2);

        assertThat(在庫()).isEqualByComparingTo("25");
        assertThat(画面("/materials/orders")).contains("入荷完了");
        入荷する(番号, "1", 3).andExpect(status().isUnprocessableContent());
    }

    @Tag("US-45-AC2")
    @Tag("US-45-AC3")
    @WithMockUser(username = "admin", roles = "製造課")
    @Test
    void 工程の完了で資材が払い出され_訂正すると差の分が直り_マイナスでも登録できる() throws Exception {
        String ロット = "LT-" + 目印;

        mvc.perform(post("/production-lots/" + ロット + "/results/1").with(csrf())
                        .param("quantity", "100").param("setup", "30").param("worker", "WK-" + 目印)
                        .param("request", UUID.randomUUID().toString()))
                .andExpect(status().is3xxRedirection());

        assertThat(在庫()).isEqualByComparingTo("-25");

        String 実績 = jdbcTemplate.queryForObject(
                "SELECT \"実績番号\" FROM \"工程実績データ\" WHERE \"作業指示番号\" = ?", String.class, ロット);
        mvc.perform(post("/production-lots/" + ロット + "/results/1/corrections/" + 実績).with(csrf())
                        .param("quantity", "96").param("setup", "30").param("worker", "WK-" + 目印)
                        .param("correction", "数え間違い").param("reason", "材料不足")
                        .param("request", UUID.randomUUID().toString()))
                .andExpect(status().is3xxRedirection());

        assertThat(在庫()).isEqualByComparingTo("-24");
    }

    @Tag("US-45-AC3")
    @WithMockUser(username = "admin", roles = "製造課")
    @Test
    void 資材構成を変えた後の訂正も_元の使用量で差の分だけ直る() throws Exception {
        String ロット = "LT-" + 目印;
        mvc.perform(post("/production-lots/" + ロット + "/results/1").with(csrf())
                        .param("quantity", "100").param("setup", "30").param("worker", "WK-" + 目印)
                        .param("request", UUID.randomUUID().toString()))
                .andExpect(status().is3xxRedirection());
        jdbcTemplate.update("UPDATE \"部品構成表\" SET \"使用量\" = 1 WHERE \"資材品目コード\" = ?", 資材);
        String 実績 = jdbcTemplate.queryForObject(
                "SELECT \"実績番号\" FROM \"工程実績データ\" WHERE \"作業指示番号\" = ?", String.class, ロット);

        mvc.perform(post("/production-lots/" + ロット + "/results/1/corrections/" + 実績).with(csrf())
                        .param("quantity", "96").param("setup", "30").param("worker", "WK-" + 目印)
                        .param("correction", "数え間違い").param("reason", "材料不足")
                        .param("request", UUID.randomUUID().toString()))
                .andExpect(status().is3xxRedirection());

        assertThat(在庫()).isEqualByComparingTo("-24");
    }

    @Test
    void 画面にない値を送っても_理由を示して断る() throws Exception {
        数える("abc", "1", "理由").andExpect(status().isUnprocessableContent());
        mvc.perform(post("/materials/stocks/NONE").with(csrf()).param("book", "0").param("counted", "1")
                        .param("reason", "理由").param("requestId", UUID.randomUUID().toString()))
                .andExpect(status().isUnprocessableContent());
    }

    @Tag("US-45-AC4")
    @Test
    void 実在庫を入力すると_差を理由とともに記録して在庫を合わせる() throws Exception {
        数える("0", "12.5", "").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("差があるときは、理由を入力してください")));
        数える("0", "12.5", "数え直し").andExpect(redirectedUrl("/materials/stocks"));
        数える("0", "3", "古い画面").andExpect(status().isConflict());

        assertThat(在庫()).isEqualByComparingTo("12.5");
        assertThat(画面("/materials/stocks")).contains("12.5 kg");
        assertThat(jdbcTemplate.queryForObject("SELECT \"理由\" FROM \"資材調整データ\" WHERE \"品目コード\" = ?",
                String.class, 資材)).isEqualTo("数え直し");
    }

    private String 発注番号() {
        return jdbcTemplate.queryForObject(
                "SELECT \"発注番号\" FROM \"資材発注データ\" WHERE \"資材品目コード\" = ?", String.class, 資材);
    }

    private java.math.BigDecimal 在庫() {
        return jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(\"在庫数量\"), 0) FROM \"在庫残高\" WHERE \"品目コード\" = ?",
                java.math.BigDecimal.class, 資材);
    }

    private ResultActions 入荷する(String 番号, String 数量, int 版) throws Exception {
        return mvc.perform(post("/materials/orders/" + 番号 + "/receipts").with(csrf()).param("quantity", 数量)
                .param("version", String.valueOf(版)));
    }

    private ResultActions 数える(String 帳簿, String 実数, String 理由) throws Exception {
        return mvc.perform(post("/materials/stocks/" + 資材).with(csrf()).param("book", 帳簿).param("counted", 実数)
                .param("reason", 理由).param("requestId", UUID.randomUUID().toString()));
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
