package com.example.productionmanagement.quality.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.割り当て済みの数;
import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.確定したロットの用意;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.quality.application.検査の登録;
import com.example.productionmanagement.quality.domain.検査;
import com.example.productionmanagement.quality.domain.検査の内容;
import com.example.productionmanagement.quality.domain.検査数;
import com.example.productionmanagement.shared.確定要求ID;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutor;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 検査待ちのロットを検査し、合格した数を製品在庫に載せる（S-10、S-11、US-26、US-27）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = {"品質管理課", "生産管理課"})
class 検査と製品在庫Test {

    private static final LocalDate 初日 = LocalDate.of(2039, 2, 7);

    /** DB は共有なので、テストごとに別の製品、担当者、ロットを使う。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private final String ロット = "LT-" + 目印;
    private final String 検査の画面 = "/production-lots/" + ロット + "/inspection";
    private final String 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo")).toString();

    @Autowired
    private 受注リポジトリ 受注;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 検査の登録 登録;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 仕上完了のロットを用意する() {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, 初日);
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, ロット);
    }

    @Tag("US-23-AC3")
    @Tag("US-26-AC1")
    @Tag("US-26-AC6")
    @Test
    void 検査待ちには_仕上完了のロットだけが出る() throws Exception {
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, ロット + "-B", "仕掛", 初日.plusDays(7));

        assertThat(画面("/")).contains("href=\"/inspections\"", "href=\"/stocks\"");
        assertThat(画面("/inspections")).contains("<td>" + ロット + "</td>", "製品 " + 目印, "href=\"" + 検査の画面 + "\"")
                .doesNotContain(ロット + "-B");
        assertThat(画面(検査の画面)).contains("100 個", "担当 " + 目印, "name=\"passed\"", "name=\"failed\"");
    }

    @Tag("US-01-AC4")
    @Tag("US-26-AC1")
    @Tag("US-26-AC2")
    @Tag("US-26-AC3")
    @Tag("US-27-AC1")
    @Test
    void 全数を合格にすると_検査済になり_合格した数が在庫に載って引き当てられる() throws Exception {
        登録する("100", "0").andExpect(redirectedUrl("/inspections"))
                .andExpect(flash().attribute("message", ロット + " の検査を登録し、合格した 100 個を製品在庫に計上しました。"));

        assertThat(状態()).isEqualTo("検査済 2 admin");
        assertThat(検査()).containsExactly("1 FINISH " + 目印 + " " + 今日 + " WK-" + 目印 + " 100 100 0 合格 admin");
        assertThat(受払()).containsExactly("1 検査入庫 100 0 admin", "2 引当 0 100 admin");
        assertThat(監査ログ()).containsExactly("admin 確定 成功 " + ロット + " 合格 100 個、不合格 0 個");
        assertThat(画面("/inspections")).doesNotContain(ロット);
        assertThat(在庫の行()).containsPattern("(?s)<td>100</td>.*<td>100</td>.*<td>0</td>.*<td>" + 今日 + "</td>");
        assertThat(jdbcTemplate.queryForObject("""
                SELECT "工程検査番号" FROM "工程検査データ" WHERE "作業指示番号" = ?""", String.class, ロット))
                .matches("IN-\\d{6}-\\d{4}");
    }

    @Tag("US-27-AC2")
    @Tag("US-27-AC3")
    @Test
    void 在庫は製品名_区分_顧客で絞り込め_一覧表に出せる() throws Exception {
        登録する("100", "0");
        String 顧客 = jdbcTemplate.queryForObject("""
                SELECT MAX(d."取引先コード") FROM "受注明細データ" d
                JOIN "品目マスタ" m ON m."品目コード" = d."品目コード" WHERE m."品名" = ?""", String.class, "製品 " + 目印);
        String 絞り込み = "?name=" + 目印 + "&category=プレス加工製品&customer=" + 顧客;

        assertThat(画面("/stocks" + 絞り込み)).contains("製品 " + 目印, "在庫一覧表を印刷する", "最終入出庫日", ">" + 今日 + "<");
        assertThat(画面("/stocks/print" + 絞り込み)).contains("在庫一覧表 " + 今日, "製品 " + 目印, "id=\"print\"");
        assertThat(画面("/stocks?name=" + 目印 + "&category=板金加工製品")).contains("製品在庫は、ありません");
        assertThat(画面("/stocks?name=" + 目印 + "&customer=NOBODY")).contains("製品在庫は、ありません");
    }

    @Test
    void 検査を終えたロットを開くと内容が出て_別の要求の二度目は断る() throws Exception {
        登録する("100", "0");

        assertThat(画面(検査の画面)).contains("IN-", "担当 " + 目印, "合格").doesNotContain("name=\"passed\"");
        登録する("100", "0").andExpect(status().isConflict())
                .andExpect(content().string(containsString("このロットの検査は、すでに登録されています")));
        assertThat(検査()).hasSize(1);
        assertThat(受払()).hasSize(2);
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
        assertThat(監査ログ()).hasSize(1);
        assertThat(受払()).hasSize(2);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            ''  | 0 | 合格数は、0〜999,999 の整数で入力してください
            99  | 0 | 合格数と不合格数の合計を、検査待ちの 100 個に合わせてください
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

    @Test
    void 全量を引き当てた受注明細は_引当済になり_不足数から消える() throws Exception {
        assertThat(画面("/order-balance")).contains("<td>" + 目印 + " 製品 " + 目印 + "</td>");
        登録する("100", "0");

        assertThat(受注明細()).isEqualTo("引当済 2 admin");
        assertThat(jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', h."引当数量"::int, h."引当契機", h."作成者") FROM "受注引当データ" h
                JOIN "在庫情報" z ON z."ID" = h."在庫ID" WHERE z."作業指示番号" = ?""", String.class, ロット))
                .containsExactly("100 検査時自動 admin");
        assertThat(画面("/order-balance")).doesNotContain("製品 " + 目印);
    }

    @Test
    void ロットの対応数量までしか引き当てず_足りない受注明細は状態を変えない() throws Exception {
        jdbcTemplate.update("""
                UPDATE "作業指示受注対応データ" SET "対応数量" = 60 WHERE "作業指示番号" = ?""", ロット);

        登録する("100", "0");

        assertThat(受払()).containsExactly("1 検査入庫 100 0 admin", "2 引当 0 60 admin");
        assertThat(受注明細()).isEqualTo("受注済 1 test");
        assertThat(不足数の列()).startsWith("40", "40", "0", "0");
    }

    /** ロットは別でも、同じ受注明細を押さえるので、合わせて受注の数までしか引き当てない。 */
    @Test
    void 同じ受注明細に応える二つのロットを同時に検査しても_受注の数を超えて引き当てない() throws SQLException {
        String 別のロット = ロット + "-B";
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, 別のロット, "仕掛", 初日.plusDays(7));
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, 別のロット);

        try (ExecutorService 並行 = Executors.newFixedThreadPool(2);
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 文 = 先客.prepareStatement("""
                        SELECT 1 FROM "受注明細データ" WHERE "受注番号" = ? FOR UPDATE""")) {
            先客.setAutoCommit(false);
            文.setString(1, "SO-" + 目印);
            文.execute();
            Executor ログインしたまま = new DelegatingSecurityContextExecutor(並行, TestSecurityContextHolder.getContext());
            List<CompletableFuture<検査>> 作業 = Stream.of(ロット, 別のロット).map(番号 -> CompletableFuture
                    .supplyAsync(() -> 登録.登録する(new ロット番号(番号), 全数合格()), ログインしたまま)).toList();
            await().untilAsserted(() -> assertThat(jdbcTemplate.queryForObject("""
                    SELECT count(*) FROM pg_stat_activity
                    WHERE wait_event_type = 'Lock' AND datname = current_database()""", Integer.class)).isEqualTo(2));
            先客.rollback();
            assertThat(作業.stream().map(CompletableFuture::join).toList()).hasSize(2);
        }

        assertThat(jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "在庫数量"::int, "引当済数"::int) FROM "在庫残高" WHERE "品目コード" = ?""",
                String.class, 目印)).containsExactlyInAnyOrder("100 100", "100 0");
        assertThat(受注明細()).isEqualTo("引当済 2 admin");
    }

    @Tag("US-26-AC4")
    @Test
    void 不合格があると処置待ちになり_合格分を引き当てて_受注明細は計画済のまま() throws Exception {
        登録する("90", "10").andExpect(flash().attribute("message",
                ロット + " の検査を登録し、合格した 90 個を製品在庫に計上しました。不合格の 10 個は、生産管理課の処置を待ちます。"));

        assertThat(状態()).isEqualTo("処置待ち 2 admin");
        assertThat(受払()).containsExactly("1 検査入庫 90 0 admin", "2 引当 0 90 admin");
        assertThat(受注明細()).startsWith("計画済 ");
        assertThat(不足数の列()).startsWith("10", "0", "0", "10");
        assertThat(画面("/stocks")).contains("href=\"/dispositions\"");
        assertThat(画面("/dispositions")).contains(ロット, "合格 90 個、不合格 10 個");
        assertThat(mvc.perform(get("/production-plans/2030-01-07").with(user("p").roles("生産管理課")))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8))
                .contains("処置を決めていないロットが", "href=\"/dispositions\"");
        assertThat(画面(検査の画面)).contains("IN-").doesNotContain("name=\"passed\"");
        登録する("90", "10").andExpect(status().isConflict());
    }

    @Test
    void 処置待ちの分は_受注の側でも計画中の数に数える() throws Exception {
        登録する("90", "10");

        assertThat(受注.割り当て済みの数(new 受注明細番号(new 受注番号("SO-" + 目印), 1)))
                .isEqualTo(new 割り当て済みの数(90, 10));
    }

    @Tag("US-26-AC5")
    @Test
    void 不合格の分を廃棄すると_検査済になり_足りない受注明細は不足に戻る() throws Exception {
        登録する("90", "10");

        廃棄する(" 傷 ").andExpect(redirectedUrl("/dispositions"))
                .andExpect(flash().attribute("message", ロット + " の不合格の 10 個を廃棄しました。"));

        assertThat(状態()).isEqualTo("検査済 3 admin");
        assertThat(受注明細()).startsWith("受注済 ");
        assertThat(不足数の列()).startsWith("10", "0", "0", "10");
        assertThat(処置()).containsExactly("廃棄 10 傷 admin");
        assertThat(画面("/dispositions")).doesNotContain(ロット);
        廃棄する("").andExpect(flash().attribute("error", "このロットの処置は、すでに登録されています"));
        assertThat(処置()).hasSize(1);
    }

    @Tag("US-26-AC6")
    @Test
    void 全数が不合格なら_在庫には何も載せず_検査の前のロットは廃棄できない() throws Exception {
        廃棄する("").andExpect(flash().attribute("error", "処置を待つロットではありません"));

        登録する("0", "100");

        assertThat(状態()).isEqualTo("処置待ち 2 admin");
        assertThat(受払()).isEmpty();
        廃棄する("");
        assertThat(処置()).containsExactly("廃棄 100 admin");
        assertThat(受注明細()).startsWith("受注済 ");
    }

    @Tag("US-26-AC4")
    @Test
    void 手直しに戻すと_仕上の完了を受け直し_戻した分だけを再検査する() throws Exception {
        登録する("90", "10");

        手直しする().andExpect(flash().attribute("message",
                ロット + " の不合格の 10 個を手直しに戻しました。現場の生産指示に出ます。"));

        assertThat(状態()).isEqualTo("仕掛 3 admin");
        assertThat(受注明細()).startsWith("計画済 ");
        assertThat(不足数の列()).startsWith("10", "0", "10", "0");
        assertThat(現場の画面("/work-instructions/" + 今日)).contains(ロット, "手直し中（10 個）");
        手直しを完了する("11").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("手直しの数より多くは、登録できません")));
        手直しを完了する("10").andExpect(status().is3xxRedirection());

        assertThat(状態()).startsWith("仕上完了 ");
        assertThat(画面(検査の画面)).contains("10 個", "name=\"passed\"");
        登録する("10", "0").andExpect(redirectedUrl("/inspections"));
        assertThat(状態()).startsWith("検査済 ");
        assertThat(受注明細()).startsWith("引当済 ");
        assertThat(処置()).containsExactly("手直し 10 admin");
        assertThat(受払()).containsExactly("1 検査入庫 90 0 admin", "2 引当 0 90 admin",
                "3 検査入庫 10 0 admin", "4 引当 0 10 admin");
    }

    private ResultActions 手直しする() throws Exception {
        return mvc.perform(post("/production-lots/" + ロット + "/rework").with(csrf())
                .param("request", UUID.randomUUID().toString()).param("reason", ""));
    }

    private ResultActions 手直しを完了する(String 数) throws Exception {
        return mvc.perform(post("/production-lots/" + ロット + "/results/3").with(csrf())
                .with(user("admin").roles("製造課"))
                .param("request", UUID.randomUUID().toString()).param("quantity", 数).param("worker", "WK-" + 目印));
    }

    private String 現場の画面(String パス) throws Exception {
        return mvc.perform(get(パス).with(user("admin").roles("製造課"))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private ResultActions 廃棄する(String 理由) throws Exception {
        return mvc.perform(post("/production-lots/" + ロット + "/discard").with(csrf())
                .param("request", UUID.randomUUID().toString()).param("reason", 理由));
    }

    private List<String> 処置() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', d."処置区分", d."処置数量"::int, d."理由", d."作成者") FROM "検査処置データ" d
                JOIN "工程検査データ" i ON i."工程検査番号" = d."工程検査番号" WHERE i."作業指示番号" = ?""", String.class, ロット);
    }

    @Test
    void 引当の途中で失敗したら_検査も在庫も残らない() {
        String 要求 = UUID.randomUUID().toString();
        UUID 引当の要求 = 確定要求ID.読む(要求).分ける("SO-" + 目印 + "-1");
        jdbcTemplate.update("""
                INSERT INTO "在庫情報" ("場所コード", "品目コード", "在庫開始日", "作成者", "更新者")
                VALUES ('WH-PRODUCT', ?, now(), 'test', 'test')""", 目印);
        jdbcTemplate.update("""
                INSERT INTO "受注引当データ" ("受注明細ID", "在庫ID", "引当数量", "引当契機", "引当要求ID", "作成者", "更新者")
                SELECT m."ID", z."ID", 1, '手動', CAST(? AS UUID), 'test', 'test' FROM "受注明細データ" m
                JOIN "在庫情報" z ON z."品目コード" = m."品目コード" WHERE m."受注番号" = ?""", 引当の要求.toString(), "SO-" + 目印);

        assertThatThrownBy(() -> 登録する("100", "0", 要求)).hasRootCauseInstanceOf(SQLException.class);
        何も残っていない();
        assertThat(受注明細()).isEqualTo("受注済 1 test");
    }

    private 検査の内容 全数合格() {
        return new 検査の内容(new 検査数(100, 0), new 担当者コード("WK-" + 目印), new 確定要求ID(UUID.randomUUID()));
    }

    private void 何も残っていない() {
        assertThat(検査()).isEmpty();
        assertThat(監査ログ()).isEmpty();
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

    private List<String> 不足数の列() throws Exception {
        String 行 = 画面("/order-balance").split("<td>" + 目印 + " 製品 " + 目印 + "</td>")[1].split("</tr>")[0];
        return Stream.of(行.split("<[^>]+>")).map(String::strip).filter(列 -> !列.isEmpty()).toList();
    }

    private String 受注明細() {
        return jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', "ステータス", "バージョン", "更新者") FROM "受注明細データ" WHERE "受注番号" = ?""",
                String.class, "SO-" + 目印);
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

    private List<String> 監査ログ() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "ログインID", "操作", "結果", "備考") FROM "監査ログデータ"
                WHERE "テーブル名" = '工程検査データ' AND "レコードID" LIKE 'IN-%' AND "備考" LIKE ?""",
                String.class, ロット + " %");
    }

    private List<String> 受払() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', u."受払連番", u."受払区分", u."在庫増減数"::int, u."引当増減数"::int, u."作成者")
                FROM "在庫受払データ" u JOIN "在庫情報" z ON z."ID" = u."在庫ID"
                WHERE z."作業指示番号" = ? ORDER BY u."受払連番\"""", String.class, ロット);
    }
}
