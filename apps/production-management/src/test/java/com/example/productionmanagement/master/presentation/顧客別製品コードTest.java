package com.example.productionmanagement.master.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.顧客の用意;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.BeforeEach;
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

/** 顧客側の製品コードと、自社の製品を対応づける（US-03、S-15）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "営業")
class 顧客別製品コードTest {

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
    void 顧客と製品を用意する() {
        顧客の用意.月次依頼の顧客(jdbcTemplate, 顧客(), "顧客", "倉庫");
        製品を用意する(製品(), "鍋 " + 目印, null);
    }

    @Tag("US-03-AC4")
    @Test
    void 対応づけると一覧に出て_外すと消え_どちらも履歴に残る() throws Exception {
        assertThat(画面()).contains("登録した対応は、まだありません");
        対応づける("HC/01 & A", 製品(), 1).andExpect(redirectedUrl(場所()));
        assertThat(画面()).contains("HC/01 &amp; A", 製品() + " 鍋 " + 目印, "HC/01 &amp; Aの対応を外す");

        外す("HC/01 & A", 2).andExpect(redirectedUrl(場所()));

        assertThat(対応()).isEmpty();
        assertThat(jdbcTemplate.queryForList("""
                SELECT CAST("操作種別" AS VARCHAR) FROM "変更履歴データ"
                WHERE "テーブル名" = '顧客別製品コード' AND "レコードID" = ? ORDER BY "変更履歴データ"."ID"
                """, String.class,
                顧客() + "/HC/01 & A")).containsExactly("INSERT", "DELETE");
    }

    @Test
    void 同じ顧客の同じ顧客側製品コードは断り_別の顧客なら登録できる() throws Exception {
        対応づける("HC-01", 製品(), 1);

        対応づける(" HC-01 ", 製品(), 2).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("顧客側製品コード HC-01 は、すでに登録されています")));

        assertThat(対応()).hasSize(1);
        String 別の顧客 = "D-" + 目印;
        顧客の用意.週次発注の顧客(jdbcTemplate, 別の顧客, "別の顧客");
        mvc.perform(post("/masters/customers/" + 別の顧客 + "/products").with(csrf()).param("clientCode", "HC-01")
                .param("product", 製品()).param("version", "1")).andExpect(status().is3xxRedirection());
    }

    @ParameterizedTest
    @CsvSource({"'', P, 顧客側製品コードを入力してください", "HC-01, '', 製品を選んでください", "HC-01, NONE, 製品を選んでください"})
    void 誤りがあると登録せず_入力が残る(String 顧客側, String 選んだ製品, String 理由) throws Exception {
        対応づける(顧客側, 選んだ製品, 1).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)))
                .andExpect(content().string(containsString("name=\"clientCode\" value=\"" + 顧客側 + "\"")));

        assertThat(対応()).isEmpty();
    }

    @Test
    void 無効な製品には対応づけられず_対応づけた後に無効にしても一覧に残る() throws Exception {
        String 無効 = "Q-" + 目印;
        製品を用意する(無効, "無効な鍋", "2026-12-01");
        対応づける("HC-02", 無効, 1).andExpect(status().isUnprocessableContent());
        対応づける("HC-01", 製品(), 1);

        jdbcTemplate.update("UPDATE \"品目マスタ\" SET \"適用停止日\" = '2026-12-01' WHERE \"品目コード\" = ?", 製品());

        assertThat(画面()).contains("HC-01").doesNotContain("value=\"" + 製品() + "\"");
    }

    @Test
    void ほかの人が先に変えていたら断り_ない顧客は見つからない() throws Exception {
        対応づける("HC-01", 製品(), 1);

        対応づける("HC-02", 製品(), 1).andExpect(status().isConflict());
        外す("HC-01", 1).andExpect(status().isConflict())
                .andExpect(content().string(containsString("ほかの人が先に変えました")));

        assertThat(対応()).hasSize(1);
        mvc.perform(get("/masters/customers/NONE/products")).andExpect(status().isNotFound());
        mvc.perform(post(場所()).with(csrf())).andExpect(status().isUnprocessableContent());
    }

    private void 製品を用意する(String コード, String 名前, String 停止日) {
        jdbcTemplate.update("""
                INSERT INTO "品目マスタ"
                    ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "適用停止日", "作成者", "更新者")
                VALUES (?, ?, '製品', 'プレス加工製品', 'アルミ', 'PCS', CAST(? AS DATE), 'test', 'test')""", コード, 名前, 停止日);
    }

    private ResultActions 対応づける(String 顧客側, String 選んだ製品, int 版) throws Exception {
        return mvc.perform(post(場所()).with(csrf()).param("clientCode", 顧客側).param("product", 選んだ製品)
                .param("version", String.valueOf(版)));
    }

    private ResultActions 外す(String 顧客側, int 版) throws Exception {
        return mvc.perform(post(場所() + "/remove").with(csrf()).param("clientCode", 顧客側)
                .param("version", String.valueOf(版)));
    }

    private String 顧客() {
        return "C-" + 目印;
    }

    private String 製品() {
        return "P-" + 目印;
    }

    private String 場所() {
        return "/masters/customers/" + 顧客() + "/products";
    }

    private String 画面() throws Exception {
        return mvc.perform(get(場所())).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private List<Map<String, Object>> 対応() {
        return jdbcTemplate.queryForList("SELECT * FROM \"顧客別製品コード\" WHERE \"取引先コード\" = ?", 顧客());
    }
}
