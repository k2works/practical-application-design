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
import java.util.Map;
import java.util.UUID;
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

/** 顧客を発注条件と納品先とともに登録し、変える（US-03、S-15）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "営業")
class 顧客の登録Test {

    private static final String 一覧 = "/masters/customers";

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

    @Test
    void 週次発注の顧客を登録すると_採番され_最初の納品先が既定になる() throws Exception {
        登録する("X社PB", "週次発注", "発注日起算", "7").andExpect(redirectedUrl(一覧));

        assertThat(顧客()).containsEntry("顧客区分", "X社PB").containsEntry("発注方式", "週次発注")
                .containsEntry("納期条件区分", "発注日起算").containsEntry("納期日数", 7)
                .containsEntry("既定納品先番号", 1).containsEntry("取引先区分", "得意先").containsEntry("作成者", "admin");
        assertThat(コード()).matches("CUS-\\d{3,}");
        assertThat(納品先(1)).containsEntry("納品先名", "倉庫 " + 目印).containsEntry("納品リードタイム日数", 2);
        assertThat(画面(一覧).split(名前(), 2)[1].split("</tr>")[0])
                .contains("X社PB", "週次発注", "発注日から 7 日", "倉庫 " + 目印);
    }

    @Test
    void 月次依頼の顧客は_受注登録で選べる() throws Exception {
        卸売企業を登録する();

        assertThat(顧客()).containsEntry("納期日数", null);
        assertThat(画面("/orders/new?customer=" + コード())).contains(名前(), "納品指定日", "倉庫 " + 目印);
    }

    @Tag("US-03-AC2")
    @ParameterizedTest
    @CsvSource({
        "'', 月次依頼, 納品指定日, '', 顧客区分を選んでください",
        "卸売企業, '', 納品指定日, '', 発注方式を選んでください",
        "卸売企業, 月次依頼, '', '', 納期の決め方を選んでください",
        "卸売企業, 週次発注, 発注日起算, 7, 卸売企業の発注方式は、月次依頼にしてください",
        "X社PB, 週次発注, 発注日起算, '', 納期日数を入力してください",
        "X社PB, 週次発注, 発注日起算, 百, '納期日数は、0〜99 の整数で入力してください'"
    })
    void 誤りがあると登録せず_理由が出て入力が残る(String 区分, String 方式, String 納期, String 日数, String 理由)
            throws Exception {
        登録する(区分, 方式, 納期, 日数).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)))
                .andExpect(content().string(containsString("value=\"" + 名前() + "\"")))
                .andExpect(content().string(containsString("value=\"倉庫 " + 目印 + "\"")));

        assertThat(jdbcTemplate.queryForList("SELECT 1 FROM \"取引先マスタ\" WHERE \"取引先名\" = ?", 名前())).isEmpty();
    }

    @Test
    void 納品先を足して_既定を選び直せる() throws Exception {
        卸売企業を登録する();
        納品先を送る("", "第二倉庫", "", 1).andExpect(redirectedUrl(場所("/edit")));
        assertThat(納品先(2)).containsEntry("納品先名", "第二倉庫").containsEntry("納品リードタイム日数", null);
        assertThat(画面(場所("/edit"))).contains("第二倉庫", "未定");

        変更する(名前(), "2", 2).andExpect(redirectedUrl(一覧));

        assertThat(顧客()).containsEntry("既定納品先番号", 2).containsEntry("バージョン", 3);
        assertThat(画面("/orders/new?customer=" + コード())).contains("第二倉庫");
    }

    @Test
    void 納品先の名前とリードタイムを変えられ_変更前の値が履歴に残る() throws Exception {
        卸売企業を登録する();
        assertThat(画面(場所("/destinations/1/edit"))).contains("納品先の変更", "value=\"倉庫 " + 目印 + "\"", "value=\"2\"");

        納品先を送る("/1", "新しい倉庫", "3", 1).andExpect(redirectedUrl(場所("/edit")));

        assertThat(納品先(1)).containsEntry("納品先名", "新しい倉庫").containsEntry("納品リードタイム日数", 3);
        assertThat(jdbcTemplate.queryForObject("""
                SELECT "変更前データ" ->> '納品先名' FROM "変更履歴データ"
                WHERE "テーブル名" = '納品先マスタ' AND "レコードID" = ?""", String.class, コード() + "/1"))
                .isEqualTo("倉庫 " + 目印);
    }

    @ParameterizedTest
    @CsvSource({
        "'', 2, 納品先名を入力してください",
        "倉庫, 100, '納品リードタイムは、0〜99 の整数で入力してください'"
    })
    void 納品先の誤りは_登録でも変更でも断る(String 名前, String 日数, String 理由) throws Exception {
        卸売企業を登録する();
        assertThat(画面(場所("/destinations/new"))).contains("納品先の登録");

        for (String 番号 : new String[] {"", "/1"}) {
            納品先を送る(番号, 名前, 日数, 1).andExpect(status().isUnprocessableContent())
                    .andExpect(content().string(containsString(理由)))
                    .andExpect(content().string(containsString("value=\"" + 日数 + "\"")));
        }

        assertThat(顧客()).containsEntry("バージョン", 1);
    }

    @Test
    void 既定の納品先は_登録した納品先から選ぶ() throws Exception {
        卸売企業を登録する();

        変更する("後の名前", "2", 1).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("既定の納品先を選んでください")))
                .andExpect(content().string(containsString("value=\"後の名前\"")));
    }

    @Test
    void ほかの人が先に変えていたら_いまの値を示して断る() throws Exception {
        卸売企業を登録する();
        変更する(名前(), "1", 1);

        変更する("後の人の名前", "1", 1).andExpect(status().isConflict())
                .andExpect(content().string(containsString("ほかの人が先に変えました")))
                .andExpect(content().string(containsString("value=\"" + 名前() + "\"")));
        納品先を送る("", "後の倉庫", "", 1).andExpect(status().isConflict());
        納品先を送る("/1", "後の倉庫", "", 1).andExpect(status().isConflict())
                .andExpect(content().string(containsString("value=\"倉庫 " + 目印 + "\"")));

        assertThat(jdbcTemplate.queryForList("SELECT 1 FROM \"納品先マスタ\" WHERE \"納品先名\" = '後の倉庫'")).isEmpty();
    }

    @Tag("US-03-AC3")
    @Test
    void 項目が送られなくても_ない顧客や納品先でも_理由を返す() throws Exception {
        assertThat(画面(一覧 + "/new")).contains("顧客の登録");
        mvc.perform(post(一覧).with(csrf())).andExpect(status().isUnprocessableContent());
        mvc.perform(get(一覧 + "/NONE/edit")).andExpect(status().isNotFound());
        卸売企業を登録する();
        mvc.perform(post(場所("")).with(csrf())).andExpect(status().isUnprocessableContent());
        mvc.perform(post(場所("/destinations")).with(csrf())).andExpect(status().isUnprocessableContent());
        mvc.perform(get(場所("/destinations/9/edit"))).andExpect(status().isNotFound());
        納品先を送る("/9", "倉庫", "", 1).andExpect(status().isNotFound());
    }

    private void 卸売企業を登録する() throws Exception {
        登録する("卸売企業", "月次依頼", "納品指定日", "").andExpect(redirectedUrl(一覧));
    }

    private ResultActions 登録する(String 区分, String 方式, String 納期, String 日数) throws Exception {
        return mvc.perform(post(一覧).with(csrf()).param("name", 名前()).param("category", 区分)
                .param("orderMethod", 方式).param("deliveryTerm", 納期).param("days", 日数)
                .param("destinationName", "倉庫 " + 目印).param("leadTime", "2"));
    }

    private ResultActions 変更する(String 新しい名前, String 既定, int 版) throws Exception {
        return mvc.perform(post(場所("")).with(csrf()).param("name", 新しい名前).param("category", "卸売企業")
                .param("orderMethod", "月次依頼").param("deliveryTerm", "納品指定日").param("destination", 既定)
                .param("version", String.valueOf(版)));
    }

    private ResultActions 納品先を送る(String 番号, String 納品先名, String 日数, int 版) throws Exception {
        return mvc.perform(post(場所("/destinations" + 番号)).with(csrf()).param("destinationName", 納品先名)
                .param("leadTime", 日数).param("version", String.valueOf(版)));
    }

    private String 名前() {
        return "顧客 " + 目印;
    }

    private String コード() {
        return (String) 顧客().get("取引先コード");
    }

    private String 場所(String 操作) {
        return 一覧 + "/" + コード() + 操作;
    }

    private String 画面(String 場所) throws Exception {
        return mvc.perform(get(場所)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private Map<String, Object> 顧客() {
        return jdbcTemplate.queryForMap("""
                SELECT t."取引先コード", CAST(t."取引先区分" AS VARCHAR) AS "取引先区分", t."バージョン", t."作成者",
                       CAST(k."顧客区分" AS VARCHAR) AS "顧客区分", CAST(k."発注方式" AS VARCHAR) AS "発注方式",
                       CAST(k."納期条件区分" AS VARCHAR) AS "納期条件区分", k."納期日数", k."既定納品先番号"
                FROM "取引先マスタ" t JOIN "顧客マスタ" k ON k."取引先コード" = t."取引先コード"
                WHERE t."取引先名" = ?""", 名前());
    }

    private Map<String, Object> 納品先(int 番号) {
        return jdbcTemplate.queryForMap("""
                SELECT * FROM "納品先マスタ" WHERE "取引先コード" = ? AND "納品先番号" = ?""", コード(), 番号);
    }
}
