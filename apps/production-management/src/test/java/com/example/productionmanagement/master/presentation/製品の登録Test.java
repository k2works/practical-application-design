package com.example.productionmanagement.master.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 製品を登録し、一覧で確かめる（US-01、S-15）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "生産管理課")
class 製品の登録Test {

    private static final String 一覧 = "/masters/products";
    private static final String 入力の画面 = "/masters/products/new";

    /** DB は共有なので、テストごとに別の製品名を使う。 */
    private final String 製品名 = "ブラケット " + UUID.randomUUID();

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Tag("US-01-AC1")
    @Test
    void 入力の画面で製品区分を選べる() throws Exception {
        mvc.perform(get(入力の画面))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("プレス加工製品")))
                .andExpect(content().string(containsString("板金加工製品")));
    }

    @Test
    void 登録すると製品コードが付き_一覧に出る() throws Exception {
        登録する(製品名, "プレス加工製品", "アルミ", "中")
                .andExpect(redirectedUrl(一覧))
                .andExpect(flash().attribute("registered", matchesPattern("PROD-\\d{4,}")));

        mvc.perform(get(一覧))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(製品名)));
        assertThat(jdbcTemplate.queryForMap("""
                SELECT CAST("品目区分" AS VARCHAR) AS "品目区分", CAST("製品区分" AS VARCHAR) AS "製品区分",
                       "材質", "価格帯", "単位コード", "作成者", "更新者"
                FROM "品目マスタ" WHERE "品名" = ?""", 製品名))
                .containsEntry("品目区分", "製品")
                .containsEntry("製品区分", "プレス加工製品")
                .containsEntry("材質", "アルミ")
                .containsEntry("価格帯", "中")
                .containsEntry("単位コード", "PCS")
                .containsEntry("作成者", "admin")
                .containsEntry("更新者", "admin");
    }

    @Test
    void 登録した製品コードを一覧の画面で知らせる() throws Exception {
        mvc.perform(get(一覧).flashAttr("registered", "PROD-9999"))
                .andExpect(content().string(containsString("PROD-9999 を登録しました")));
        mvc.perform(get(一覧)).andExpect(content().string(not(containsString("を登録しました"))));
    }

    @Test
    void 価格帯は決めずに登録できる() throws Exception {
        登録する(製品名, "板金加工製品", "ステンレス", "").andExpect(redirectedUrl(一覧));

        assertThat(jdbcTemplate.queryForMap("SELECT \"価格帯\" FROM \"品目マスタ\" WHERE \"品名\" = ?", 製品名))
                .containsEntry("価格帯", null);
        mvc.perform(get(一覧)).andExpect(content().string(containsString(製品名)));
    }

    @Tag("US-01-AC3")
    @Test
    void 同じ名前の製品も_別の製品コードで登録できる() throws Exception {
        登録する(製品名, "プレス加工製品", "アルミ", "");
        登録する(製品名, "プレス加工製品", "ステンレス", "");

        assertThat(jdbcTemplate.queryForObject(
                "SELECT count(DISTINCT \"品目コード\") FROM \"品目マスタ\" WHERE \"品名\" = ?", Integer.class, 製品名))
                .isEqualTo(2);
    }

    @Tag("US-06-AC3")
    @ParameterizedTest
    @CsvSource({
        "'',   プレス加工製品, 入力した材質, 製品名を入力してください",
        "'　', プレス加工製品, 入力した材質, 製品名を入力してください",
        "A,    '',             入力した材質, 製品区分を選んでください",
        "A,    樹脂加工製品,   入力した材質, 製品区分を選んでください"
    })
    void 誤りがあると登録されず_理由が出て入力が残る(String 名前, String 区分, String 材質, String 理由) throws Exception {
        int 前の件数 = 製品の件数();

        登録する(名前, 区分, 材質, "")
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)))
                .andExpect(content().string(containsString("value=\"入力した材質\"")));

        assertThat(製品の件数()).isEqualTo(前の件数);
    }

    @Test
    void 誤りがあっても_選んだ製品区分は残る() throws Exception {
        登録する(製品名, "板金加工製品", "", "")
                .andExpect(content().string(containsString("材質を入力してください")))
                .andExpect(content().string(matchesPattern("(?s).*value=\"板金加工製品\"\\s+selected=\"selected\".*")));
    }

    @Test
    void 項目が送られなくても_理由を出して断る() throws Exception {
        mvc.perform(post(一覧).with(csrf()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("製品名を入力してください")));
    }

    @Test
    void 入力に含まれるタグは_文字として表示する() throws Exception {
        登録する(製品名 + "<script>", "プレス加工製品", "アルミ", "");

        mvc.perform(get(一覧))
                .andExpect(content().string(containsString(製品名 + "&lt;script&gt;")))
                .andExpect(content().string(not(containsString("<script>"))));
    }

    @Tag("US-22-AC4")
    @Test
    @WithAnonymousUser
    void 未ログインでは開くことも登録することもできない() throws Exception {
        mvc.perform(get(一覧)).andExpect(redirectedUrl("/login"));
        mvc.perform(get(入力の画面)).andExpect(redirectedUrl("/login"));
        登録する(製品名, "プレス加工製品", "アルミ", "").andExpect(redirectedUrl("/login"));
    }

    @Tag("US-04-AC2")
    @Test
    void ホームから製品の一覧へ移れる() throws Exception {
        mvc.perform(get("/")).andExpect(content().string(containsString("href=\"" + 一覧 + "\"")));
    }

    private ResultActions 登録する(String 名前, String 区分, String 材質, String 価格帯) throws Exception {
        return mvc.perform(post(一覧).with(csrf())
                .param("name", 名前)
                .param("category", 区分)
                .param("material", 材質)
                .param("priceRange", 価格帯));
    }

    private int 製品の件数() {
        return jdbcTemplate.queryForList("SELECT \"ID\" FROM \"品目マスタ\"").size();
    }
}
