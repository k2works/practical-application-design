package com.example.productionmanagement.sales.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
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

/** 受注明細の数量・納期の変更と取消（US-09）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "sales", roles = "営業")
class 受注の変更Test {

    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private final String 番号 = "OD-" + 目印;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 受注済の明細を用意する() {
        jdbcTemplate.update("""
                INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分", "作成者", "更新者")
                VALUES (?, ?, '得意先', 'test', 'test')""", 目印, "顧客 " + 目印);
        jdbcTemplate.update("""
                INSERT INTO "納品先マスタ" ("取引先コード", "納品先番号", "納品先名", "納品リードタイム日数", "作成者", "更新者")
                VALUES (?, 1, '倉庫', 1, 'test', 'test')""", 目印);
        jdbcTemplate.update("""
                INSERT INTO "顧客マスタ" ("取引先コード", "顧客区分", "発注方式", "納期条件区分", "納期日数",
                                          "既定納品先番号", "作成者", "更新者")
                VALUES (?, '卸売企業', '月次依頼', '納品指定日', NULL, 1, 'test', 'test')""", 目印);
        jdbcTemplate.update("""
                INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "作成者", "更新者")
                VALUES (?, '鍋', '製品', 'プレス加工製品', '鉄', 'PCS', 'test', 'test')""", 目印);
        jdbcTemplate.update("""
                INSERT INTO "受注データ" ("受注番号", "取引先コード", "受注日", "発注方式", "作成者", "更新者")
                VALUES (?, ?, DATE '2026-01-05', '月次依頼', 'test', 'test')""", 番号, 目印);
        jdbcTemplate.update("""
                INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期",
                                            "納品先番号", "作成者", "更新者")
                VALUES (?, 1, ?, ?, 100, DATE '2099-01-10', 1, 'test', 'test')""", 番号, 目印, 目印);
    }

    @Test
    void 受注済の明細は_数量と納期を変えられ_前後が履歴に残る() throws Exception {
        assertThat(本文()).contains("100 個", "変更する", "この受注明細を取り消す");

        変える("120", "2099-02-01", "100", "2099-01-10").andExpect(status().is3xxRedirection());
        変える("120", "2099-02-01", "100", "2099-01-10").andExpect(status().is3xxRedirection());

        assertThat(明細()).isEqualTo("120 2099-02-01 受注済");
        assertThat(jdbcTemplate.queryForList("""
                SELECT CONCAT_WS(' ', "変更前データ" ->> '受注数量', "変更後データ" ->> '受注数量', "変更者")
                FROM "変更履歴データ" WHERE "テーブル名" = '受注明細データ' AND "レコードID" = ?""",
                String.class, 番号 + "/1")).containsExactly("100.00 120.00 sales");
        変える("130", "2099-02-01", "100", "2099-01-10").andExpect(status().isConflict());
        変える("0", "2099-02-01", "120", "2099-02-01").andExpect(status().isUnprocessableContent());
        変える("130", "2000-01-01", "120", "2099-02-01").andExpect(status().isUnprocessableContent());
    }

    @Test
    void 取り消すと_受注残から消える() throws Exception {
        取り消す("営業").andExpect(status().is3xxRedirection());

        assertThat(明細()).isEqualTo("100 2099-01-10 取消");
        assertThat(本文()).contains("取消").doesNotContain("変更する");
        取り消す("営業").andExpect(status().isConflict());
        変える("120", "2099-02-01", "100", "2099-01-10").andExpect(status().isUnprocessableContent());
    }

    @Test
    void 計画済の明細は_営業は変えられず_生産管理課は取り消せる() throws Exception {
        jdbcTemplate.update("UPDATE \"受注明細データ\" SET \"ステータス\" = '計画済' WHERE \"受注番号\" = ?", 番号);

        assertThat(本文()).contains("生産管理課に連絡してください").doesNotContain("変更する", "この受注明細を取り消す");
        取り消す("営業").andExpect(status().isUnprocessableContent());
        変える("120", "2099-02-01", "100", "2099-01-10").andExpect(status().isUnprocessableContent());
        取り消す("生産管理課").andExpect(status().is3xxRedirection());
        assertThat(明細()).isEqualTo("100 2099-01-10 取消");
    }

    private String 明細() {
        return jdbcTemplate.queryForObject("""
                SELECT CONCAT_WS(' ', CAST("受注数量" AS INTEGER), "納期", "ステータス")
                FROM "受注明細データ" WHERE "受注番号" = ?""", String.class, 番号);
    }

    private ResultActions 変える(String 数量, String 納期, String 元の数量, String 元の納期) throws Exception {
        return mvc.perform(post("/orders/{n}/1/change", 番号).with(csrf()).param("quantity", 数量)
                .param("deliveryDate", 納期).param("openedQuantity", 元の数量).param("openedDate", 元の納期));
    }

    private ResultActions 取り消す(String 役割) throws Exception {
        return mvc.perform(post("/orders/{n}/1/cancel", 番号).with(csrf()).with(user("sales").roles(役割)));
    }

    private String 本文() throws Exception {
        return mvc.perform(get("/orders/{n}/1/change", 番号)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }
}
