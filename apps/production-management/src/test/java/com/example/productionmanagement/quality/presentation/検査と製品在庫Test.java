package com.example.productionmanagement.quality.presentation;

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
import com.example.productionmanagement.database.確定したロットの用意;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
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

/** 検査待ちのロットを検査し、合格した数を製品在庫に載せる（S-10、S-11、US-26、US-27）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser("admin")
class 検査と製品在庫Test {

    private static final LocalDate 初日 = LocalDate.of(2039, 2, 7);

    /** DB は共有なので、テストごとに別の製品、担当者、ロットを使う。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private final String ロット = "LT-" + 目印;
    private final String 検査の画面 = "/production-lots/" + ロット + "/inspection";
    private final String 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo")).toString();

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 仕上完了のロットを用意する() {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, 初日);
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, ロット);
    }

    @Test
    void 検査待ちには_仕上完了のロットだけが出る() throws Exception {
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, ロット + "-B", "仕掛", 初日.plusDays(7));

        assertThat(画面("/")).contains("href=\"/inspections\"", "href=\"/stocks\"");
        assertThat(画面("/inspections")).contains("<td>" + ロット + "</td>", "製品 " + 目印, "href=\"" + 検査の画面 + "\"")
                .doesNotContain(ロット + "-B");
        assertThat(画面(検査の画面)).contains("100 個", "担当 " + 目印, "name=\"passed\"", "name=\"failed\"");
    }

    @Test
    void 全数を合格にすると_検査済になり_合格した数が在庫に載る() throws Exception {
        登録する("100", "0").andExpect(redirectedUrl("/inspections"))
                .andExpect(flash().attribute("message", ロット + " の検査を登録し、合格した 100 個を製品在庫に計上しました。"));

        assertThat(状態()).isEqualTo("検査済 2 admin");
        assertThat(検査()).containsExactly("1 FINISH " + 目印 + " " + 今日 + " WK-" + 目印 + " 100 100 0 合格 admin");
        assertThat(受払()).containsExactly("1 検査入庫 100 0 admin");
        assertThat(画面("/inspections")).doesNotContain(ロット);
        assertThat(在庫の行()).containsPattern("(?s)<td>100</td>.*<td>0</td>.*<td>100</td>.*<td>" + 今日 + "</td>");
        assertThat(jdbcTemplate.queryForObject("""
                SELECT "工程検査番号" FROM "工程検査データ" WHERE "作業指示番号" = ?""", String.class, ロット))
                .matches("IN-\\d{6}-\\d{4}");
    }

    @Test
    void 検査を終えたロットを開くと内容が出て_別の要求の二度目は断る() throws Exception {
        登録する("100", "0");

        assertThat(画面(検査の画面)).contains("IN-", "担当 " + 目印, "合格").doesNotContain("name=\"passed\"");
        登録する("100", "0").andExpect(status().isConflict())
                .andExpect(content().string(containsString("このロットの検査は、すでに登録されています")));
        assertThat(検査()).hasSize(1);
        assertThat(受払()).hasSize(1);
    }

    @Test
    void 同じ要求を送り直すと_一度目の結果を返し_違う内容なら断る() throws Exception {
        String 要求 = UUID.randomUUID().toString();
        登録する("100", "0", 要求);
        jdbcTemplate.update("""
                UPDATE "担当者マスタ" SET "適用停止日" = CURRENT_DATE - 1 WHERE "担当者コード" = ?""", "WK-" + 目印);

        登録する("100", "0", 要求).andExpect(redirectedUrl("/inspections"));
        登録する("99", "1", 要求).andExpect(status().isConflict())
                .andExpect(content().string(containsString("すでに別の内容で受け付けています")));
        assertThat(検査()).hasSize(1);
        assertThat(受払()).hasSize(1);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            ''  | 0 | 合格数は、0〜999,999 の整数で入力してください
            99  | 0 | 合格数と不合格数の合計を、検査待ちの 100 個に合わせてください
            99  | 1 | 不合格の登録は、まだできません
            """)
    void 誤った入力は_理由を出して断り_何も残さない(String 合格, String 不合格, String 理由) throws Exception {
        登録する(合格, 不合格).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)))
                .andExpect(content().string(containsString(
                        "name=\"passed\" inputmode=\"numeric\" value=\"" + 合格 + "\"")))
                .andExpect(content().string(containsString("value=\"WK-" + 目印 + "\" selected=\"selected\"")));
        何も残っていない();
    }

    @Test
    void 止めた担当者は選べず_項目が送られなければ断る() throws Exception {
        jdbcTemplate.update("""
                UPDATE "担当者マスタ" SET "適用停止日" = CURRENT_DATE - 1 WHERE "担当者コード" = ?""", "WK-" + 目印);

        登録する("100", "0").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("担当者を選んでください")));
        mvc.perform(post(検査の画面).with(csrf())).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("画面を開き直して、もう一度入力してください")));
        何も残っていない();
    }

    @ParameterizedTest
    @CsvSource({"計画", "指示済", "仕掛"})
    void 仕上完了の前のロットや_ないロットの検査は見つからない(String 前の状態) throws Exception {
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, ロット + "-B", 前の状態, 初日.plusDays(7));

        for (String 番号 : List.of(ロット + "-B", "なし")) {
            String 先 = "/production-lots/" + 番号 + "/inspection";
            mvc.perform(get(先)).andExpect(status().isNotFound());
            mvc.perform(post(先).with(csrf())).andExpect(status().isNotFound());
        }
    }

    private void 何も残っていない() {
        assertThat(検査()).isEmpty();
        assertThat(受払()).isEmpty();
        assertThat(状態()).isEqualTo("仕上完了 1 test");
    }

    private ResultActions 登録する(String 合格, String 不合格) throws Exception {
        return 登録する(合格, 不合格, UUID.randomUUID().toString());
    }

    private ResultActions 登録する(String 合格, String 不合格, String 要求) throws Exception {
        return mvc.perform(post(検査の画面).with(csrf()).param("request", 要求)
                .param("passed", 合格).param("failed", 不合格).param("inspector", "WK-" + 目印));
    }

    private String 画面(String パス) throws Exception {
        return mvc.perform(get(パス)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private String 在庫の行() throws Exception {
        return 画面("/stocks").split("<td>" + 目印 + " 製品 " + 目印 + "</td>")[1].split("</tr>")[0];
    }

    private String 状態() {
        return jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', "ステータス", "バージョン", "更新者") FROM "作業指示データ" WHERE "作業指示番号" = ?""",
                String.class, ロット);
    }

    private List<String> 検査() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "検査回", "工程コード", "品目コード", "検査日", "検査担当者コード", "検査数量"::int,
                                 "合格数"::int, "不合格数"::int, "判定", "作成者")
                FROM "工程検査データ" WHERE "作業指示番号" = ?""", String.class, ロット);
    }

    private List<String> 受払() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', u."受払連番", u."受払区分", u."在庫増減数"::int, u."引当増減数"::int, u."作成者")
                FROM "在庫受払データ" u JOIN "在庫情報" z ON z."ID" = u."在庫ID"
                WHERE z."作業指示番号" = ? ORDER BY u."受払連番\"""", String.class, ロット);
    }
}
