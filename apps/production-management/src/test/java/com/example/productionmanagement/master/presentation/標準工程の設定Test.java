package com.example.productionmanagement.master.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.設備の用意;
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

/** 製品の標準工程、使用金型、基準日程を設定する（US-02、S-15）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "生産管理課")
class 標準工程の設定Test {

    private static final String 一覧 = "/masters/products";

    /** DB は共有なので、テストごとに別の製品と設備と金型を使う。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private String 製品;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 製品と設備と金型を用意する() throws Exception {
        製品 = 製品を登録する("プレス加工製品");
        設備の用意.工程ごとの設備(jdbcTemplate, 目印);
        jdbcTemplate.update("""
                INSERT INTO "金型マスタ" ("金型コード", "金型名", "作成者", "更新者") VALUES (?, ?, 'test', 'test')""",
                金型(), "金型 " + 目印);
    }

    @Tag("US-02-AC1")
    @Tag("US-02-AC2")
    @Test
    void 変更の画面から移ると_登録のときの順番が入っている() throws Exception {
        mvc.perform(get(一覧 + "/" + 製品 + "/edit"))
                .andExpect(content().string(containsString("href=\"" + 場所(製品) + "\"")));
        mvc.perform(get(場所(製品)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("プレス加工の順番")))
                .andExpect(content().string(containsString("金型 " + 目印)))
                .andExpect(content().string(containsString("設備 " + 目印 + " ASM")))
                .andExpect(content().string(not(containsString("板金加工"))));
    }

    @Test
    void 設定した値が保存され_開き直すと入っている() throws Exception {
        設定する(List.of("1", "2", "3"), List.of("600", "", "400"), "45", 1).andExpect(redirectedUrl(一覧));

        assertThat(工程()).containsExactly("1 PRESS 600 45 " + 金型(), "2 ASM", "3 FINISH 400");
        assertThat(設備候補()).containsExactly("1 " + 目印 + "-PRESS", "3 " + 目印 + "-FINISH");
        mvc.perform(get(場所(製品)))
                .andExpect(content().string(containsString("value=\"600\"")))
                .andExpect(content().string(containsString("value=\"45\"")))
                .andExpect(content().string(containsString("value=\"" + 目印 + "-PRESS\" checked")))
                .andExpect(content().string(matchesPattern("(?s).*value=\"" + 金型() + "\"\\s+selected.*")));
    }

    @Test
    void 順番を変えたり_使わない工程を外したりできる() throws Exception {
        設定する(List.of("2", "", "1"), List.of("", "", ""), "", 1).andExpect(redirectedUrl(一覧));

        assertThat(工程()).containsExactly("1 FINISH", "2 PRESS " + 金型());
    }

    @Test
    void 入れ替える前の設定が_操作した人とともに変更履歴に残る() throws Exception {
        設定する(List.of("1", "2", "3"), List.of("600", "", ""), "45", 1);
        設定する(List.of("1", "2", "3"), List.of("700", "", ""), "45", 2);

        assertThat(jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "操作種別", "変更者", "変更前データ" ->> '基準加工数')
                FROM "変更履歴データ"
                WHERE "テーブル名" = '工程表' AND "操作種別" = 'DELETE' AND "レコードID" = ? ORDER BY "ID\"""",
                String.class, 製品 + "/1")).containsExactly("DELETE admin", "DELETE admin 600.00");
    }

    @ParameterizedTest
    @CsvSource({
        "'', '', '',     '',    使う工程に、順番を入力してください",
        "1,  1,  2,      '',    '工程の順番は、1 から続けて、重ならないように入力してください'",
        "1,  3,  '',     '',    '工程の順番は、1 から続けて、重ならないように入力してください'",
        "x,  1,  2,      '',    '工程の順番は、整数で入力してください'",
        "1,  2,  3,      0,     '1 日の加工数は、1〜999,999 の整数で入力してください'",
        "1,  2,  3,      1000000, '1 日の加工数は、1〜999,999 の整数で入力してください'",
        "1,  2,  3,      百,    '1 日の加工数は、整数で入力してください'"
    })
    void 誤りがあると変わらず_理由が出て入力が残る(
            String プレス, String 組付, String 仕上, String 加工数, String 理由) throws Exception {
        設定する(List.of(プレス, 組付, 仕上), List.of("", "", 加工数), "77", 1)
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)))
                .andExpect(content().string(containsString("value=\"77\"")));

        assertThat(工程()).containsExactly("1 PRESS", "2 ASM", "3 FINISH");
    }

    @Tag("US-02-AC3")
    @Test
    void 標準段取時間は_一日を超えて設定できない() throws Exception {
        設定する(List.of("1", "2", "3"), List.of("", "", ""), "1441", 1)
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("標準段取時間は、0〜1,440 分の整数で入力してください")));
    }

    @Test
    void 板金加工製品には_プレス加工の工程を設定できない() throws Exception {
        String 板金 = 製品を登録する("板金加工製品");
        mvc.perform(get(場所(板金))).andExpect(content().string(containsString("標準工程を設定できません")));

        mvc.perform(post(場所(板金)).with(csrf()).param("version", "1").param("process", "PRESS").param("order", "1"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("板金加工製品には、プレス加工の工程を設定できません")));

        assertThat(jdbcTemplate.queryForList("SELECT 1 FROM \"工程表\" WHERE \"品目コード\" = ?", 板金)).isEmpty();
    }

    @Tag("US-01-AC5")
    @Test
    void ほかの人が先に変えていたら断り_いまの内容を示す() throws Exception {
        設定する(List.of("1", "2", "3"), List.of("600", "", ""), "45", 1);

        設定する(List.of("1", "2", "3"), List.of("999", "", ""), "45", 1)
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("ほかの人が先に変えました")))
                .andExpect(content().string(containsString("value=\"600\"")));
    }

    @Test
    void 項目が送られなくても_ない製品でも_理由を返す() throws Exception {
        mvc.perform(post(場所(製品)).with(csrf())).andExpect(status().isUnprocessableContent());
        mvc.perform(get(場所("PROD-NONE"))).andExpect(status().isNotFound());
    }

    private ResultActions 設定する(List<String> 順番, List<String> 加工数, String 段取, int 版) throws Exception {
        return mvc.perform(post(場所(製品)).with(csrf()).param("version", String.valueOf(版))
                .param("process", "PRESS", "ASM", "FINISH")
                .param("order", 順番.toArray(String[]::new))
                .param("capacity", 加工数.toArray(String[]::new))
                .param("setup", 段取, "", "")
                .param("mold", 金型(), "", "")
                .param("machine", 目印 + "-PRESS", 目印 + "-FINISH"));
    }

    private String 製品を登録する(String 区分) throws Exception {
        String 名前 = 区分 + " " + 目印;
        mvc.perform(post(一覧).with(csrf()).param("name", 名前).param("category", 区分).param("material", "アルミ"));
        Map<String, Object> 行 = jdbcTemplate.queryForMap("SELECT \"品目コード\" FROM \"品目マスタ\" WHERE \"品名\" = ?", 名前);
        return (String) 行.get("品目コード");
    }

    private static String 場所(String コード) {
        return 一覧 + "/" + コード + "/routing";
    }

    private String 金型() {
        return "D-" + 目印;
    }

    private List<String> 工程() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "工順", "工程コード", CAST("基準加工数" AS INTEGER), CAST("段取時間" AS INTEGER), "金型コード")
                FROM "工程表" WHERE "品目コード" = ? ORDER BY "工順\"""", String.class, 製品);
    }

    private List<String> 設備候補() {
        return jdbcTemplate.queryForList("""
                SELECT "工順" || ' ' || "設備コード" FROM "工程表設備" WHERE "品目コード" = ? ORDER BY "工順\"""",
                String.class, 製品);
    }
}
