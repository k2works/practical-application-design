package com.example.productionmanagement.master.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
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

/** 設備を工程に紐づけて登録し、使わなくなった設備を無効にする（US-04、S-15）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "生産管理課")
class 設備の登録Test {

    private static final String 一覧 = "/masters/machines";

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
    void 工程と段取の有無を付けて登録すると_一覧に出る() throws Exception {
        登録する(コード(), "3 号機", "PRESS", true).andExpect(redirectedUrl(一覧)).andExpect(flash().attributeExists("message"));

        assertThat(設備()).containsEntry("設備名", "3 号機").containsEntry("工程コード", "PRESS")
                .containsEntry("段取あり", true).containsEntry("適用停止日", null).containsEntry("作成者", "admin");
        assertThat(画面(一覧).split(コード(), 2)[1].split("</tr>")[0]).contains("3 号機", "プレス加工", "あり", "有効");
    }

    @Test
    void 段取のない設備も登録できる() throws Exception {
        登録する(コード(), "組付台", "ASM", false).andExpect(redirectedUrl(一覧));

        assertThat(設備()).containsEntry("段取あり", false);
    }

    @Tag("US-03-AC2")
    @ParameterizedTest
    @CsvSource({
        "'', 号機, PRESS, 設備コードを入力してください",
        "プレス1, 号機, PRESS, '設備コードは、半角の英数字とハイフンで、20 文字以内で入力してください'",
        "A12345678901234567890, 号機, PRESS, '設備コードは、半角の英数字とハイフンで、20 文字以内で入力してください'",
        "NG-1, '', PRESS, 設備名を入力してください",
        "NG-1, 号機, '', 工程を選んでください",
        "NG-1, 号機, NONE, 工程を選んでください"
    })
    void 誤りがあると登録せず_理由が出て入力が残る(String コード, String 名前, String 工程, String 理由) throws Exception {
        登録する(コード, 名前, 工程, true).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)))
                .andExpect(content().string(containsString("value=\"" + コード + "\"")))
                .andExpect(content().string(containsString("checked")));

        assertThat(jdbcTemplate.queryForList("SELECT 1 FROM \"設備マスタ\" WHERE \"設備コード\" = 'NG-1'")).isEmpty();
    }

    @Test
    void 使われている設備コードは断り_ある設備は変わらない() throws Exception {
        登録する(コード(), "先の設備", "PRESS", true);

        登録する(コード(), "後の設備", "ASM", false).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("設備コード " + コード() + " は、すでに使われています")));

        assertThat(設備()).containsEntry("設備名", "先の設備");
    }

    @Test
    void 名称と段取の有無を変えられ_工程は送られても変わらない() throws Exception {
        登録する(コード(), "前の名前", "PRESS", true);
        assertThat(画面(場所("/edit"))).contains("value=\"前の名前\"", "checked", "プレス加工");

        変更する("後の名前", 1).andExpect(redirectedUrl(一覧));

        assertThat(設備()).containsEntry("設備名", "後の名前").containsEntry("段取あり", false)
                .containsEntry("工程コード", "PRESS").containsEntry("バージョン", 2);
        assertThat(jdbcTemplate.queryForObject("""
                SELECT "変更前データ" ->> '設備名' FROM "変更履歴データ" WHERE "テーブル名" = '設備マスタ' AND "レコードID" = ?""",
                String.class, コード())).isEqualTo("前の名前");
    }

    @Tag("US-04-AC3")
    @Test
    void 変更の誤りと_ほかの人の変更は_理由を出して断る() throws Exception {
        登録する(コード(), "前の名前", "PRESS", true);
        変更する(" ", 1).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("設備名を入力してください")));
        変更する("先の人の名前", 1);

        変更する("後の人の名前", 1).andExpect(status().isConflict())
                .andExpect(content().string(containsString("ほかの人が先に変えました")))
                .andExpect(content().string(containsString("value=\"先の人の名前\"")));
    }

    @Test
    void 無効にすると標準工程の候補から外れ_再開すると戻る() throws Exception {
        登録する(コード(), "号機", "PRESS", true);
        String 標準工程 = "/masters/products/" + 製品() + "/routing";
        assertThat(画面(標準工程)).contains(コード());

        送る("/stop").andExpect(redirectedUrl(一覧));

        assertThat(設備().get("適用停止日")).isNotNull();
        assertThat(画面(標準工程)).doesNotContain(コード());
        assertThat(画面(一覧).split(コード(), 2)[1].split("</tr>")[0]).contains("無効");
        assertThat(画面(場所("/edit"))).contains("利用を再開する");
        送る("/resume").andExpect(redirectedUrl(一覧));
        assertThat(画面(標準工程)).contains(コード());
    }

    @Test
    void 二度無効にしても_初めの日と版は変わらない() throws Exception {
        登録する(コード(), "号機", "PRESS", true);
        送る("/stop");
        Map<String, Object> 一度目 = 設備();

        送る("/stop").andExpect(redirectedUrl(一覧));

        assertThat(設備()).isEqualTo(一度目);
    }

    @Tag("US-03-AC1")
    @Test
    void 項目が送られなくても_ない設備でも_理由を返す() throws Exception {
        assertThat(画面(一覧 + "/new")).contains("設備の登録", "プレス加工");
        mvc.perform(post(一覧).with(csrf())).andExpect(status().isUnprocessableContent());
        mvc.perform(get(場所("/edit"))).andExpect(status().isNotFound());
        送る("/stop").andExpect(status().isNotFound());
    }

    private ResultActions 登録する(String コード, String 名前, String 工程, boolean 段取) throws Exception {
        return mvc.perform(post(一覧).with(csrf()).param("code", コード).param("name", 名前).param("process", 工程)
                .param("setup", String.valueOf(段取)));
    }

    /** 段取の欄は、印を外すと送られない。 */
    private ResultActions 変更する(String 名前, int 版) throws Exception {
        return mvc.perform(post(場所("")).with(csrf()).param("name", 名前).param("process", "ASM")
                .param("version", String.valueOf(版)));
    }

    private ResultActions 送る(String 操作) throws Exception {
        return mvc.perform(post(場所(操作)).with(csrf()));
    }

    private String 製品() throws Exception {
        String 名前 = "製品 " + 目印;
        mvc.perform(post("/masters/products").with(csrf()).param("name", 名前).param("category", "プレス加工製品")
                .param("material", "アルミ"));
        return jdbcTemplate.queryForObject("SELECT \"品目コード\" FROM \"品目マスタ\" WHERE \"品名\" = ?", String.class, 名前);
    }

    private String コード() {
        return "M-" + 目印;
    }

    private String 場所(String 操作) {
        return 一覧 + "/" + コード() + 操作;
    }

    private String 画面(String 場所) throws Exception {
        return mvc.perform(get(場所)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private Map<String, Object> 設備() {
        return jdbcTemplate.queryForMap("SELECT * FROM \"設備マスタ\" WHERE \"設備コード\" = ?", コード());
    }
}
