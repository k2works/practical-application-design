package com.example.productionmanagement.planning.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.出荷待ちの用意;
import com.example.productionmanagement.database.確定したロットの用意;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** 受注明細を分けて、まとめて、見込を足してロットを作る（US-13）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "planner", roles = "生産管理課")
class ロットの分割と合算Test {

    /** DB は共有なので、テストごとに別の製品、受注、在庫を使う。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 12);
    private final String 受注 = "SO-" + 目印;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    /** 1 行目は引当済。2 行目は 60 個、3 行目は 70 個で、納期は 3 行目が早い。 */
    @BeforeEach
    void 割り当てを待つ二つの受注明細を用意する() {
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, 目印);
        明細を足す(2, 60, "2039-03-10");
        明細を足す(3, 70, "2039-01-10");
    }

    @Test
    void 一つの受注明細を二つのロットに分けても_不足数が合う() throws Exception {
        作る("", Map.of(2, "25")).andExpect(redirectedUrl(場所()));

        assertThat(状態(2)).isEqualTo("受注済");
        assertThat(画面()).contains("<dt>計画中</dt><dd>25 個</dd>", "<dt>不足数</dt><dd>105 個</dd>");
        作る("", Map.of(2, "36")).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(受注 + "-2 に充てる数は、割り当て待ちの 35 個までにしてください")))
                .andExpect(content().string(containsString("value=\"36\"")));

        作る("", Map.of(2, "35")).andExpect(redirectedUrl(場所()));
        assertThat(状態(2)).isEqualTo("計画済");
        assertThat(ロット()).containsExactly("25 2:25", "35 2:35");
        assertThat(画面()).contains("<dt>計画中</dt><dd>60 個</dd>", "<dt>不足数</dt><dd>70 個</dd>");
    }

    @Tag("US-13-AC3")
    @Test
    void 分けた残りは_一覧のボタンでまとめて作れる() throws Exception {
        作る("", Map.of(2, "25"));

        mvc.perform(post("/production-lots").with(csrf()).param("order", 受注).param("line", "2"))
                .andExpect(redirectedUrl("/order-balance"));

        assertThat(ロット()).containsExactly("25 2:25", "35 2:35");
    }

    @Tag("US-13-AC4")
    @Test
    void 二つの受注明細と見込を_一つのロットにまとめる() throws Exception {
        作る(" 10 ", Map.of(2, "60", 3, "70")).andExpect(redirectedUrl(場所()));

        assertThat(ロット()).containsExactly("140 2:60,3:70");
        assertThat(状態(2) + 状態(3)).isEqualTo("計画済計画済");
        assertThat(画面()).contains("<dt>不足数</dt><dd>0 個</dd>");
        assertThat(計画の画面()).contains(
                "140 個（受注 " + 受注 + "-2 に 60 個、受注 " + 受注 + "-3 に 70 個、見込 10 個）");
    }

    @Tag("US-18-AC4")
    @Test
    void 見込だけのロットは_不足数を変えない() throws Exception {
        作る("50", Map.of()).andExpect(redirectedUrl(場所()));

        assertThat(ロット()).containsExactly("50 ");
        assertThat(画面()).contains("<dt>計画中</dt><dd>0 個</dd>", "<dt>不足数</dt><dd>130 個</dd>",
                "見込で 50 個を計画しています");
        assertThat(計画の画面()).contains("50 個（見込 50 個）");
    }

    @Test
    void 受注を取り消すと_充てていた数は見込になる() throws Exception {
        作る("", Map.of(2, "60"));
        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "ステータス" = '取消', "取消日時" = now()
                WHERE "受注番号" = ? AND "受注行番号" = 2""", 受注);

        assertThat(計画の画面()).contains("60 個（見込 60 個）");
        assertThat(画面()).contains("見込で 60 個を計画しています", "<dt>計画中</dt><dd>0 個</dd>");
    }

    @Test
    void 同じ要求を送り直しても_ロットは一つだけできる() throws Exception {
        String 要求 = UUID.randomUUID().toString();
        送る(要求, "50", Map.of()).andExpect(redirectedUrl(場所()));

        送る(要求, "50", Map.of()).andExpect(status().isConflict())
                .andExpect(content().string(containsString("このロットは、すでに作っています")));
        送る("x", "50", Map.of()).andExpect(status().isUnprocessableContent());

        assertThat(ロット()).hasSize(1);
    }

    @Tag("US-18-AC2")
    @Tag("US-18-AC3")
    @Tag("US-18-AC4")
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            2 | ''  | ロットで作る数の合計は、1〜999,999 個にしてください
            2 | 0   | ロットで作る数の合計は、1〜999,999 個にしてください
            2 | 1.5 | ロットで作る数は、0〜999,999 の整数で入力してください
            2 | -1  | ロットで作る数は、0〜999,999 の整数で入力してください
            1 | 1   | この受注明細は、すでに計画されています
            9 | 1   | 受注明細を選んでください
            x | 1   | 受注明細を選び直してください
            """)
    void 作れない数や受注明細は_理由を出して断る(String 行, String 数, String 理由) throws Exception {
        送る(UUID.randomUUID().toString(), "", Map.of(受注 + "/" + 行, 数))
                .andExpect(status().isUnprocessableContent()).andExpect(content().string(containsString(理由)));

        assertThat(ロット()).isEmpty();
    }

    @Test
    void 作り始めていないロットを取り消すと_受注の不足に戻り_二度は取り消せない() throws Exception {
        作る("", Map.of(2, "60"));
        String 番号 = jdbcTemplate.queryForObject("""
                SELECT "作業指示番号" FROM "作業指示データ" WHERE "品目コード" = ? AND "ステータス" = '計画'""", String.class, 目印);
        assertThat(状態(2)).isEqualTo("計画済");

        取り消す(番号, "cancel", 9).andExpect(flash().attribute("error", containsString("他の人が先に更新しました")));
        取り消す(番号, "remainder-cancel", 1)
                .andExpect(flash().attribute("error", "このロットには、取り消せる残りがありません"));
        取り消す(番号, "cancel", 1).andExpect(flash().attribute("message", 番号 + " を取り消しました。"));

        assertThat(状態(2)).isEqualTo("受注済");
        assertThat(jdbcTemplate.queryForList("""
                SELECT "備考" FROM "監査ログデータ" WHERE "テーブル名" = '作業指示データ' AND "レコードID" = ?""",
                String.class, 番号)).containsExactly("ロットの取消");
        assertThat(ロット()).containsExactly("60 2:60");
        assertThat(計画の画面()).doesNotContain(番号);
        取り消す(番号, "cancel", 2).andExpect(flash().attribute("error", "作り始めたロットは、取り消せません"));
    }

    private ResultActions 取り消す(String 番号, String 操作, int 版) throws Exception {
        return mvc.perform(post("/production-lots/{番号}/" + 操作, 番号).with(csrf())
                .param("week", "2039-01-03").param("version", String.valueOf(版)));
    }

    @Tag("US-26-AC3")
    @Test
    void ほかの製品の受注明細には_充てられない() throws Exception {
        String 別 = UUID.randomUUID().toString().substring(0, 12);
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, 別);

        送る(UUID.randomUUID().toString(), "", Map.of("SO-" + 別 + "/1", "1"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("受注明細を選び直してください")));
    }

    @Tag("US-11-AC2")
    @Test
    @WithMockUser(username = "admin", roles = {"生産管理課", "品質管理課"})
    void 合算したロットの合格数は_納期の早い受注明細から引き当て_見込は未引当に残る() throws Exception {
        作る("10", Map.of(2, "60", 3, "30"));
        String 番号 = jdbcTemplate.queryForObject("""
                SELECT "作業指示番号" FROM "作業指示データ" WHERE "品目コード" = ? AND "ステータス" = '計画'""", String.class, 目印);
        仕上まで進める(番号);

        mvc.perform(post("/production-lots/{number}/inspection", 番号).with(csrf())
                        .param("request", UUID.randomUUID().toString()).param("passed", "100").param("failed", "0")
                        .param("inspector", "WK-" + 目印)).andExpect(redirectedUrl("/inspections"));

        assertThat(jdbcTemplate.queryForList("""
                SELECT m."受注行番号" || ':' || h."引当数量"::int FROM "受注引当データ" h
                JOIN "受注明細データ" m ON m."ID" = h."受注明細ID"
                JOIN "在庫情報" z ON z."ID" = h."在庫ID" WHERE z."作業指示番号" = ? ORDER BY h."ID\"""",
                String.class, 番号)).containsExactly("3:30", "2:60");
        assertThat(状態(2) + 状態(3)).isEqualTo("引当済受注済");
        assertThat(画面()).contains("<dt>未引当在庫</dt><dd>10 個</dd>", "<dt>不足数</dt><dd>30 個</dd>");
    }

    private void 仕上まで進める(String 番号) {
        jdbcTemplate.update("""
                UPDATE "作業指示データ" SET "ステータス" = '指示済' WHERE "作業指示番号" = ?""", 番号);
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, 番号);
    }

    private ResultActions 作る(String 見込, Map<Integer, String> 行ごとの数) throws Exception {
        return 送る(UUID.randomUUID().toString(), 見込, 行ごとの数.entrySet().stream()
                .collect(Collectors.toMap(一つ -> 受注 + "/" + 一つ.getKey(), Map.Entry::getValue)));
    }

    private ResultActions 送る(String 要求, String 見込, Map<String, String> 明細ごとの数) throws Exception {
        MockHttpServletRequestBuilder 送信 = post(場所() + "/lots").with(csrf())
                .param("request", 要求).param("forecast", 見込);
        明細ごとの数.forEach((明細, 数) -> 送信.param("quantity:" + 明細, 数));
        return mvc.perform(送信);
    }

    private String 場所() {
        return "/order-balance/" + 目印;
    }

    private String 画面() throws Exception {
        return mvc.perform(get(場所())).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private String 計画の画面() throws Exception {
        return mvc.perform(get("/production-plans/2039-01-10")).andReturn().getResponse().getContentAsString();
    }

    private void 明細を足す(int 行, int 数, String 納期) {
        jdbcTemplate.update("""
                INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期",
                                              "納品先番号", "作成者", "更新者")
                VALUES (?, ?, ?, ?, ?, CAST(? AS DATE), 1, 'test', 'test')""", 受注, 行, 目印, 目印, 数, 納期);
    }

    private String 状態(int 行) {
        return jdbcTemplate.queryForObject("""
                SELECT "ステータス"::text FROM "受注明細データ" WHERE "受注番号" = ? AND "受注行番号" = ?""",
                String.class, 受注, 行);
    }

    /** 新しく作ったロットの、数量と、受注明細の行ごとの対応数量。 */
    private List<String> ロット() {
        return jdbcTemplate.queryForList("""
                SELECT concat(w."作業指示数"::int, ' ', string_agg(m."受注行番号" || ':' || c."対応数量"::int, ','
                              ORDER BY m."受注行番号"))
                FROM "作業指示データ" w
                LEFT JOIN "作業指示受注対応データ" c ON c."作業指示番号" = w."作業指示番号"
                LEFT JOIN "受注明細データ" m ON m."ID" = c."受注明細ID"
                WHERE w."品目コード" = ? AND w."作成者" = 'planner'
                GROUP BY w."作業指示番号", w."作業指示数" ORDER BY w."作業指示番号\"""", String.class, 目印);
    }
}
