package com.example.productionmanagement.production.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.確定したロットの用意;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.production.application.完了の登録;
import com.example.productionmanagement.production.domain.加工数;
import com.example.productionmanagement.production.domain.完了の内容;
import com.example.productionmanagement.production.domain.段取時間;
import com.example.productionmanagement.production.domain.確定要求ID;
import com.example.productionmanagement.shared.業務ルール違反;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;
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
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

/** 生産指示を見て、3 つの工程の完了を順に登録する（US-20、22、23、S-07、S-08）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser("admin")
class 生産指示と実績Test {

    private static final LocalDate 初日 = LocalDate.of(2039, 1, 3);
    private static final String 指示の画面 = "/work-instructions/";

    /** DB は共有なので、テストごとに別の製品、設備、担当者、ロットを使う。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private final String ロット = "LT-" + 目印;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 完了の登録 登録;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 確定したロットを用意する() {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, 初日);
    }

    @Test
    void 今日の生産指示を開き_前後の日へ移れる() throws Exception {
        LocalDate 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo"));

        mvc.perform(get("/work-instructions")).andExpect(redirectedUrl(指示の画面 + 今日));
        assertThat(画面(指示の画面 + 初日)).contains("href=\"" + 指示の画面 + 初日.minusDays(1) + "\"",
                "href=\"" + 指示の画面 + 初日.plusDays(1) + "\"");
        assertThat(画面("/")).contains("href=\"/work-instructions\"");
        assertThat(画面(指示の画面 + "2000-01-01")).contains("この日の生産指示は、ありません");
    }

    @ParameterizedTest
    @CsvSource({"1999-12-31", "2100-01-01", "x"})
    void 扱わない日は見つからない(String 日) throws Exception {
        mvc.perform(get(指示の画面 + "{日}", 日)).andExpect(status().isNotFound());
    }

    @Test
    void 設備ごとに段取順で並び_確定前のロットは出ない() throws Exception {
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, ロット + "-B", "計画", 初日);
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, ロット + "-A", "指示済", 初日);

        String 欄 = 設備の欄(初日, "PRESS");

        assertThat(欄).contains("製品 " + 目印, "プレス加工", "着手できる").doesNotContain(ロット + "-B");
        assertThat(欄.indexOf("<td>" + ロット + "</td>")).isPositive().isLessThan(欄.indexOf(ロット + "-A"));
        assertThat(設備の欄(初日.plusDays(1), "ASM")).contains("前工程未完了").doesNotContain("href=");
    }

    @Test
    void 三つの工程を順に登録すると_仕上完了になる() throws Exception {
        MvcResult 結果 = 登録する(1, "100", "30").andExpect(redirectedUrl(指示の画面 + 初日)).andReturn();

        assertThat(mvc.perform(get(指示の画面 + 初日).flashAttrs(結果.getFlashMap())).andReturn().getResponse()
                .getContentAsString()).contains(ロット + " のプレス加工を、100 個で完了しました");
        assertThat(状態()).isEqualTo("仕掛 2 admin");
        assertThat(設備の欄(初日, "PRESS")).contains("完了");
        assertThat(設備の欄(初日.plusDays(1), "ASM")).contains("着手できる");
        登録する(2, "100", null).andExpect(redirectedUrl(指示の画面 + 初日.plusDays(1)));
        assertThat(状態()).isEqualTo("仕掛 3 admin");
        登録する(3, "100", null).andExpect(redirectedUrl(指示の画面 + 初日.plusDays(2)));

        assertThat(状態()).isEqualTo("仕上完了 4 admin");
        assertThat(実績()).containsExactly("1 1 完了 100 30 WK-" + 目印 + " admin",
                "2 1 完了 100 WK-" + 目印 + " admin", "3 1 完了 100 WK-" + 目印 + " admin");
        assertThat(jdbcTemplate.queryForList("""
                SELECT "実績番号" FROM "工程実績データ" WHERE "作業指示番号" = ?""", String.class, ロット))
                .allMatch(番号 -> 番号.matches("PR-\\d{6}-\\d{5}")).doesNotHaveDuplicates();
    }

    @Test
    void 段取時間の欄は_プレス加工だけに出る() throws Exception {
        assertThat(画面(実績の画面(1))).contains("name=\"setup\"", "name=\"quantity\"", "担当 " + 目印, "100 個");
        登録する(1, "100", "0");
        assertThat(画面(実績の画面(2))).contains("name=\"quantity\"").doesNotContain("name=\"setup\"");
    }

    @Test
    void 前の工程が終わっていなければ_入力欄を出さず_送られても断る() throws Exception {
        assertThat(画面(実績の画面(2))).contains("前の工程が完了していないので、登録できません").doesNotContain("name=\"quantity\"");

        登録する(2, "100", null).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("前の工程が完了していないので、登録できません")));
        assertThat(実績()).isEmpty();
        assertThat(状態()).isEqualTo("指示済 1 test");
    }

    @Test
    void 完了した工程を開くと登録した内容が出て_二度目は断る() throws Exception {
        登録する(1, "100", "30");

        assertThat(画面(実績の画面(1))).contains("担当 " + 目印, "30 分", "PR-").doesNotContain("name=\"quantity\"");
        登録する(1, "100", "30").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("この工程の完了は、すでに登録されています")));
        assertThat(実績()).hasSize(1);
    }

    @ParameterizedTest
    @CsvSource(textBlock = """
            '', 30, 加工数は、0〜999,999 の整数で入力してください
            99, 30, 加工数が予定の 100 個と違います
            100, '', 段取時間を入力してください
            100, 2000, 段取時間は、0〜1,440 分の整数で入力してください
            """)
    void 誤った入力は_理由を出して断り_入力した値を残す(String 数, String 段取, String 理由) throws Exception {
        登録する(1, 数, 段取).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)))
                .andExpect(content().string(containsString(
                        "name=\"quantity\" inputmode=\"numeric\" value=\"" + 数 + "\"")))
                .andExpect(content().string(containsString("value=\"WK-" + 目印 + "\" selected=\"selected\"")));
        assertThat(実績()).isEmpty();
    }

    @Test
    void 止めた担当者や_いない担当者は選べない() throws Exception {
        jdbcTemplate.update("""
                UPDATE "担当者マスタ" SET "適用停止日" = CURRENT_DATE - 1 WHERE "担当者コード" = ?""", "WK-" + 目印);

        assertThat(画面(実績の画面(1))).doesNotContain("担当 " + 目印);
        登録する(1, "100", "30").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("担当者を選んでください")));
        assertThat(実績()).isEmpty();
    }

    @Test
    void 項目が送られなければ断り_ないロットや確定前のロットは見つからない() throws Exception {
        mvc.perform(post(実績の画面(1)).with(csrf())).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("画面を開き直して、もう一度入力してください")));
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, ロット + "-B", "計画", 初日);
        for (String 先 : List.of("/production-lots/なし/results/1", "/production-lots/" + ロット + "-B/results/1",
                "/production-lots/" + ロット + "/results/4", "/production-lots/" + ロット + "/results/x")) {
            mvc.perform(get(先)).andExpect(status().isNotFound());
            mvc.perform(post(先).with(csrf())).andExpect(status().isNotFound());
        }
    }

    @Test
    void 同じ番号の要求が別の工程に届いても_二つ目は記録しない() throws Exception {
        String 要求 = UUID.randomUUID().toString();
        登録する(1, "100", "30", 要求).andExpect(redirectedUrl(指示の画面 + 初日));

        登録する(2, "100", null, 要求).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("この登録は、すでに受け付けています")));
        assertThat(実績()).hasSize(1);
        assertThat(状態()).isEqualTo("仕掛 2 admin");
    }

    /** ロットを先に押さえておき、2 人が待つ形にそろえてから放す。 */
    @Test
    void 同時に登録しても_実績は一つだけ残る() throws SQLException {
        try (ExecutorService 並行 = Executors.newFixedThreadPool(2);
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 文 = 先客.prepareStatement("""
                        SELECT 1 FROM "作業指示データ" WHERE "作業指示番号" = ? FOR UPDATE""")) {
            先客.setAutoCommit(false);
            文.setString(1, ロット);
            文.execute();
            Executor ログインしたまま = new DelegatingSecurityContextExecutor(並行, TestSecurityContextHolder.getContext());
            List<CompletableFuture<String>> 作業 = Stream.generate(() -> CompletableFuture
                    .supplyAsync(this::プレス加工を終える, ログインしたまま)
                    .exceptionally(生産指示と実績Test::断った理由)).limit(2).toList();
            await().untilAsserted(() -> assertThat(待っている処理の数()).isEqualTo(2));
            先客.rollback();
            assertThat(作業.stream().map(CompletableFuture::join))
                    .containsExactlyInAnyOrder("登録した", "この工程の完了は、すでに登録されています");
        }
        assertThat(実績()).hasSize(1);
        assertThat(状態()).isEqualTo("仕掛 2 admin");
    }

    @Test
    @WithAnonymousUser
    void 未ログインでは開くことも登録することもできない() throws Exception {
        for (String 先 : List.of("/work-instructions", 指示の画面 + 初日, 実績の画面(1))) {
            mvc.perform(get(先)).andExpect(redirectedUrl("/login"));
        }
        登録する(1, "100", "30").andExpect(redirectedUrl("/login"));
        assertThat(実績()).isEmpty();
    }

    private String プレス加工を終える() {
        登録.完了する(new ロット番号(ロット), 1, new 完了の内容(new 加工数(100), new 段取時間(30),
                new 担当者コード("WK-" + 目印), new 確定要求ID(UUID.randomUUID())));
        return "登録した";
    }

    private static String 断った理由(Throwable 例外) {
        assertThat(例外).isInstanceOf(CompletionException.class).hasCauseInstanceOf(業務ルール違反.class);
        return 例外.getCause().getMessage();
    }

    private Integer 待っている処理の数() {
        return jdbcTemplate.queryForObject("""
                SELECT count(*) FROM pg_stat_activity
                WHERE wait_event_type = 'Lock' AND datname = current_database()""", Integer.class);
    }

    private ResultActions 登録する(int 工順, String 数, String 段取) throws Exception {
        return 登録する(工順, 数, 段取, UUID.randomUUID().toString());
    }

    private ResultActions 登録する(int 工順, String 数, String 段取, String 要求) throws Exception {
        var 送信 = post(実績の画面(工順)).with(csrf())
                .param("request", 要求).param("quantity", 数).param("worker", "WK-" + 目印);
        return mvc.perform(段取 == null ? 送信 : 送信.param("setup", 段取));
    }

    private String 実績の画面(int 工順) {
        return "/production-lots/" + ロット + "/results/" + 工順;
    }

    private String 画面(String パス) throws Exception {
        return mvc.perform(get(パス)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private String 設備の欄(LocalDate 日, String 工程) throws Exception {
        return 画面(指示の画面 + 日).split("aria-label=\"" + 目印 + "-" + 工程 + "\"")[1].split("</section>")[0];
    }

    private String 状態() {
        return jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', "ステータス", "バージョン", "更新者") FROM "作業指示データ" WHERE "作業指示番号" = ?""",
                String.class, ロット);
    }

    private List<String> 実績() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "工順", "実績連番", "実績区分", "加工数"::int, "段取時間", "担当者コード", "作成者")
                FROM "工程実績データ" WHERE "作業指示番号" = ? ORDER BY "ID\"""", String.class, ロット);
    }
}
