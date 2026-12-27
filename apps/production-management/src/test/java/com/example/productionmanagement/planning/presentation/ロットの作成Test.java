package com.example.productionmanagement.planning.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.顧客の用意;
import com.example.productionmanagement.master.application.製品の登録;
import com.example.productionmanagement.master.domain.価格帯;
import com.example.productionmanagement.master.domain.材質;
import com.example.productionmanagement.master.domain.製品の内容;
import com.example.productionmanagement.master.domain.製品区分;
import com.example.productionmanagement.master.domain.製品名;
import com.example.productionmanagement.planning.application.ロットの作成;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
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
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

/** 不足数を見て、受注明細からロットを作る（US-11、US-13、S-05）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "生産管理課")
class ロットの作成Test {

    private static final String 一覧 = "/order-balance";
    private static final LocalDate 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo"));

    /** DB は共有なので、テストごとに別の顧客、製品、受注を使う。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 12);
    private final String 受注 = "SO-" + 目印;

    private String 製品;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 製品の登録 製品登録;

    @Autowired
    private ロットの作成 作成;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 百個の受注を用意する() {
        製品 = 製品を登録する(製品区分.プレス加工製品);
        顧客の用意.月次依頼の顧客(jdbcTemplate, "C-" + 目印, "顧客", "倉庫");
        jdbcTemplate.update("""
                INSERT INTO "受注データ" ("受注番号", "取引先コード", "受注日", "発注方式", "作成者", "更新者")
                VALUES (?, ?, ?, '月次依頼', 'test', 'test')""", 受注, "C-" + 目印, 今日);
        明細を足す(1, 製品, "受注済");
    }

    @Tag("US-13-AC1")
    @Test
    void 製品を登録すると_製品区分に合う標準工程が付く() {
        assertThat(標準工程(製品)).containsExactly("1 PRESS admin", "2 ASM admin", "3 FINISH admin");
        assertThat(標準工程(製品を登録する(製品区分.板金加工製品))).isEmpty();
    }

    @Tag("US-02-AC4")
    @Tag("US-13-AC2")
    @Test
    void 受注の後は不足数が百になり_ロットを作ると零になる() throws Exception {
        assertThat(製品の行()).containsExactly("100", "0", "0", "100", 今日.toString(), "開く");

        MvcResult 結果 = ロットを作る(受注, "1").andExpect(redirectedUrl(一覧)).andReturn();

        assertThat(製品の行()).containsExactly("100", "0", "100", "0", 今日.toString(), "開く");
        String 番号 = ロット番号().getFirst();
        assertThat(番号).matches("LT-" + DateTimeFormatter.BASIC_ISO_DATE.format(今日) + "-\\d{3,}");
        mvc.perform(get(一覧).flashAttrs(結果.getFlashMap())).andExpect(content().string(allOf(
                containsString(番号 + " を作りました"), containsString("<dd>100 個</dd>"),
                containsString("1. プレス加工、2. 製品部品組付、3. 製品仕上"))));
    }

    @Tag("US-13-AC2")
    @Tag("US-13-AC5")
    @Test
    void 標準工程で決めた順番の工程になり_後から変えても変わらない() throws Exception {
        標準工程を設定する("1", "2", "1");
        ロットを作る(受注, "1");
        標準工程を設定する("2", "1", "2");

        assertThat(jdbcTemplate.queryForList("""
                SELECT "工程コード" FROM "作業指示明細データ" WHERE "作業指示番号" = ? ORDER BY "工順\"""",
                String.class, ロット番号().getFirst())).containsExactly("FINISH", "PRESS");
    }

    @Test
    void 作ったロットは計画の状態で_三つの工程と受注明細への対応を持つ() throws Exception {
        ロットを作る(受注, "1");

        assertThat(jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', w."作業指示日" = ?, w."作業指示数"::int, w."場所コード", w."ステータス", w."作成者",
                                 d."工順", d."工程コード", d."設備コード", d."予定日", d."段取順", c."対応数量"::int, m."受注番号")
                FROM "作業指示データ" w
                JOIN "作業指示明細データ" d ON d."作業指示番号" = w."作業指示番号"
                JOIN "作業指示受注対応データ" c ON c."作業指示番号" = w."作業指示番号"
                JOIN "受注明細データ" m ON m."ID" = c."受注明細ID"
                WHERE w."品目コード" = ? ORDER BY d."工順\"""", String.class, 今日, 製品))
                .containsExactly("t 100 WH-PRODUCT 計画 admin 1 PRESS 100 " + 受注,
                        "t 100 WH-PRODUCT 計画 admin 2 ASM 100 " + 受注,
                        "t 100 WH-PRODUCT 計画 admin 3 FINISH 100 " + 受注);
    }

    @Test
    void 受注明細は計画済になり_変更の前後と操作した人が残る() throws Exception {
        ロットを作る(受注, "1");

        assertThat(jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', "ステータス", "バージョン", "更新者") FROM "受注明細データ" WHERE "受注番号" = ?""",
                String.class, 受注)).isEqualTo("計画済 2 admin");
        assertThat(jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "変更者", "変更前データ" ->> 'ステータス', "変更後データ" ->> 'ステータス')
                FROM "変更履歴データ" WHERE "テーブル名" = '受注明細データ' AND "レコードID" = ?""",
                String.class, 受注 + "/1")).containsExactly("admin 受注済 計画済");
    }

    @Test
    void ロットを作った明細は一覧から消え_もう一度は作れない() throws Exception {
        mvc.perform(get(一覧)).andExpect(content().string(containsString("value=\"" + 受注 + "\"")));
        ロットを作る(受注, "1");

        mvc.perform(get(一覧)).andExpect(content().string(not(containsString("value=\"" + 受注 + "\""))));
        ロットを作る(受注, "1").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("この受注明細は、すでに計画されています")));
        assertThat(ロット番号()).hasSize(1);
    }

    /** 受注明細を先に押さえておき、2 人が待つ形にそろえてから放す。 */
    @Test
    void 同時に作っても_ロットは一つだけできる() throws SQLException {
        受注明細番号 番号 = new 受注明細番号(new 受注番号(受注), 1);
        try (ExecutorService 並行 = Executors.newFixedThreadPool(2);
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 文 = 先客.prepareStatement("""
                        SELECT 1 FROM "受注明細データ" WHERE "受注番号" = ? FOR UPDATE""")) {
            先客.setAutoCommit(false);
            文.setString(1, 受注);
            文.execute();
            Executor ログインしたまま = new DelegatingSecurityContextExecutor(並行);
            List<CompletableFuture<String>> 作業 = Stream.generate(() -> CompletableFuture
                    .supplyAsync(() -> 作成.作る(番号).状態().name(), ログインしたまま)
                    .exceptionally(ロットの作成Test::断った理由)).limit(2).toList();
            await().untilAsserted(() -> assertThat(待っている処理の数()).isEqualTo(2));
            先客.rollback();

            assertThat(作業.stream().map(CompletableFuture::join).toList())
                    .containsExactlyInAnyOrder("計画", "この受注明細は、すでに計画されています");
        }
        assertThat(ロット番号()).hasSize(1);
    }

    @Test
    void 板金加工製品は不足数だけを示し_ロットは作れない() throws Exception {
        String 板金 = 製品を登録する(製品区分.板金加工製品);
        明細を足す(2, 板金, "受注済");

        mvc.perform(get(一覧)).andExpect(content().string(allOf(
                containsString("作りません（板金加工製品）"), not(containsString(受注 + " の 2 行目から")))));
        ロットを作る(受注, "2").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("この製品には標準工程がないので、ロットを作れません")));
    }

    @Test
    void 納品済と取消の明細は_受注残に数えない() throws Exception {
        明細を足す(2, 製品, "納品済");
        明細を足す(3, 製品, "取消");

        assertThat(製品の行()).startsWith("100");
    }

    @ParameterizedTest
    @CsvSource({"なし, 1", "SO-, 9", "SO-, ''", "SO-, x"})
    void ない明細を選ぶと_理由を出して断る(String 番号, String 行) throws Exception {
        ロットを作る(番号.replace("SO-", 受注), 行).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("受注明細を選んでください")));
    }

    @Test
    void 項目が送られなくても_理由を出して断る() throws Exception {
        mvc.perform(post("/production-lots").with(csrf())).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("受注明細を選んでください")));
    }

    @Test
    @WithAnonymousUser
    void 未ログインでは開くことも作ることもできない() throws Exception {
        mvc.perform(get(一覧)).andExpect(redirectedUrl("/login"));
        ロットを作る(受注, "1").andExpect(redirectedUrl("/login"));
        assertThat(ロット番号()).isEmpty();
    }

    @Tag("US-13-AC3")
    @Test
    void ホームから受注残へ移れる() throws Exception {
        mvc.perform(get("/")).andExpect(content().string(containsString("href=\"" + 一覧 + "\"")));
    }

    private Integer 待っている処理の数() {
        return jdbcTemplate.queryForObject("""
                SELECT count(*) FROM pg_stat_activity
                WHERE wait_event_type = 'Lock' AND datname = current_database()""", Integer.class);
    }

    private static String 断った理由(Throwable 例外) {
        assertThat(例外).isInstanceOf(CompletionException.class).hasCauseInstanceOf(業務ルール違反.class);
        return 例外.getCause().getMessage();
    }

    private ResultActions ロットを作る(String 番号, String 行) throws Exception {
        return mvc.perform(post("/production-lots").with(csrf()).param("order", 番号).param("line", 行));
    }

    private void 標準工程を設定する(String 版, String プレスの順番, String 仕上の順番) throws Exception {
        mvc.perform(post("/masters/products/{code}/routing", 製品).with(csrf()).param("version", 版)
                        .param("process", "PRESS", "FINISH").param("order", プレスの順番, 仕上の順番))
                .andExpect(redirectedUrl("/masters/products"));
    }

    private String 製品を登録する(製品区分 区分) {
        return 製品登録.登録する(new 製品の内容(new 製品名("製品 " + 目印), 区分, new 材質("アルミ"), new 価格帯("")))
                .コード().値();
    }

    private void 明細を足す(int 行, String コード, String 状態) {
        jdbcTemplate.update("""
                INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期",
                                              "納品先番号", "ステータス", "取消日時", "作成者", "更新者")
                VALUES (?, ?, ?, ?, 100, ?, 1, CAST(? AS "受注明細ステータス"), CASE ? WHEN '取消' THEN now() END,
                        'test', 'test')""", 受注, 行, "C-" + 目印, コード, 今日, 状態, 状態);
    }

    private List<String> 標準工程(String コード) {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "工順", "工程コード", "作成者") FROM "工程表"
                WHERE "品目コード" = ? ORDER BY "工順\"""", String.class, コード);
    }

    private List<String> ロット番号() {
        return jdbcTemplate.queryForList(
                "SELECT \"作業指示番号\" FROM \"作業指示データ\" WHERE \"品目コード\" = ?", String.class, 製品);
    }

    /** 画面の、製品ごとの不足数の行から、製品名より後の列を読む。 */
    private List<String> 製品の行() throws Exception {
        String 本文 = mvc.perform(get(一覧)).andReturn().getResponse().getContentAsString();
        String 行 = 本文.split("<td>" + 製品 + " 製品 " + 目印 + "</td>")[1].split("</tr>")[0];
        return Stream.of(行.split("<[^>]+>")).map(String::strip).filter(列 -> !列.isEmpty()).toList();
    }
}
