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

/** 工程を、名称と順序で登録し、変える（US-04、S-15）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "生産管理課")
class 工程の登録Test {

    private static final String 一覧 = "/masters/processes";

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
    void 名称と順序で登録すると_順序の位置に並び_標準工程で選べる() throws Exception {
        登録する(名前(), "25", "MF-FINISH").andExpect(redirectedUrl(一覧)).andExpect(flash().attributeExists("message"));

        assertThat(工程()).containsEntry("順序", 25).containsEntry("場所コード", "MF-FINISH")
                .containsEntry("作成者", "admin");
        assertThat(工程().get("工程コード").toString()).matches("PROC-\\d{3}");
        assertThat(画面(一覧)).containsSubsequence("プレス加工", "製品部品組付", 名前(), "製品仕上場", "製品仕上");
        assertThat(画面("/masters/products/" + 製品("プレス加工製品") + "/routing")).contains(名前() + "の順番");
        assertThat(画面("/masters/products/" + 製品("板金加工製品") + "/routing")).doesNotContain(名前());
    }

    @Tag("US-03-AC2")
    @ParameterizedTest
    @CsvSource({
        "' ', 5, MF-PRESS, 工程名を入力してください",
        "検査前の洗浄, 0, MF-PRESS, '順序は、1〜999 の整数で入力してください'",
        "検査前の洗浄, 1000, MF-PRESS, '順序は、1〜999 の整数で入力してください'",
        "検査前の洗浄, 先, MF-PRESS, '順序は、1〜999 の整数で入力してください'",
        "検査前の洗浄, 5, WH-PRODUCT, 工程を行う場所を選んでください",
        "検査前の洗浄, 5, '', 工程を行う場所を選んでください"
    })
    void 誤りがあると登録せず_理由が出て入力が残る(String 名前, String 順序, String 場所, String 理由) throws Exception {
        登録する(名前, 順序, 場所).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)))
                .andExpect(content().string(containsString("value=\"" + 順序 + "\"")));

        assertThat(jdbcTemplate.queryForList("SELECT 1 FROM \"工程マスタ\" WHERE \"工程名\" = '検査前の洗浄'")).isEmpty();
    }

    @Test
    void 変えた内容が一覧に出て_前の値が変更履歴に残る() throws Exception {
        登録する(名前(), "50", "MF-PRESS");
        String コード = (String) 工程().get("工程コード");
        assertThat(画面(一覧 + "/" + コード + "/edit")).contains("value=\"" + 名前() + "\"", "value=\"50\"", コード);

        変更する(コード, 名前(), "60", 1).andExpect(redirectedUrl(一覧));

        assertThat(工程()).containsEntry("順序", 60).containsEntry("バージョン", 2);
        assertThat(jdbcTemplate.queryForObject("""
                SELECT "変更前データ" ->> '順序' FROM "変更履歴データ" WHERE "テーブル名" = '工程マスタ' AND "レコードID" = ?""",
                String.class, コード)).isEqualTo("50");
    }

    @Tag("US-01-AC5")
    @Test
    void ほかの人が先に変えていたら断り_いまの内容を示す() throws Exception {
        登録する(名前(), "50", "MF-PRESS");
        String コード = (String) 工程().get("工程コード");
        変更する(コード, 名前(), "61", 1);

        変更する(コード, 名前(), "62", 1).andExpect(status().isConflict())
                .andExpect(content().string(containsString("ほかの人が先に変えました")))
                .andExpect(content().string(containsString("value=\"61\"")));
        変更する(コード, "", "63", 2).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("value=\"63\"")));
    }

    @Test
    void 項目が送られなくても_ない工程でも_理由を返す() throws Exception {
        assertThat(画面(一覧 + "/new")).contains("工程の登録", "プレス加工場").doesNotContain("製品倉庫");
        mvc.perform(post(一覧).with(csrf())).andExpect(status().isUnprocessableContent());
        mvc.perform(get(一覧 + "/NONE/edit")).andExpect(status().isNotFound());
    }

    private ResultActions 登録する(String 名前, String 順序, String 場所) throws Exception {
        return mvc.perform(post(一覧).with(csrf()).param("name", 名前).param("order", 順序).param("place", 場所));
    }

    private ResultActions 変更する(String コード, String 名前, String 順序, int 版) throws Exception {
        return mvc.perform(post(一覧 + "/" + コード).with(csrf()).param("name", 名前).param("order", 順序)
                .param("place", "MF-PRESS").param("version", String.valueOf(版)));
    }

    private String 製品(String 区分) throws Exception {
        String 名前 = 区分 + " " + 目印;
        mvc.perform(post("/masters/products").with(csrf()).param("name", 名前).param("category", 区分)
                .param("material", "アルミ"));
        return jdbcTemplate.queryForObject("SELECT \"品目コード\" FROM \"品目マスタ\" WHERE \"品名\" = ?", String.class, 名前);
    }

    private String 名前() {
        return "洗浄 " + 目印;
    }

    private String 画面(String 場所) throws Exception {
        return mvc.perform(get(場所)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private Map<String, Object> 工程() {
        return jdbcTemplate.queryForMap("SELECT * FROM \"工程マスタ\" WHERE \"工程名\" = ?", 名前());
    }
}
