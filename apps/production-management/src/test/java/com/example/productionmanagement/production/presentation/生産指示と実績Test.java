package com.example.productionmanagement.production.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.確定したロットの用意;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.production.application.完了の受け付け方;
import com.example.productionmanagement.production.application.完了の登録;
import com.example.productionmanagement.production.domain.加工数;
import com.example.productionmanagement.production.domain.完了の内容;
import com.example.productionmanagement.production.domain.段取時間;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.確定要求ID;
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
import java.util.function.Supplier;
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
@WithMockUser(username = "admin", roles = "生産管理課")
class 生産指示と実績Test {

    private static final LocalDate 初日 = LocalDate.of(2039, 1, 3);
    private static final String 指示の画面 = "/work-instructions/";
    private static final String 違う内容の知らせ = "この登録は、すでに別の内容で受け付けています。登録済みの内容を確かめてください";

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

    @Tag("US-13-AC5")
    @Tag("US-14-AC4")
    @Tag("US-15-AC4")
    @Tag("US-17-AC2")
    @Tag("US-17-AC3")
    @Tag("US-20-AC1")
    @ParameterizedTest
    @CsvSource({"1999-12-31", "2100-01-01", "x"})
    void 扱わない日は見つからない(String 日) throws Exception {
        mvc.perform(get(指示の画面 + "{日}", 日)).andExpect(status().isNotFound());
    }

    @Tag("US-20-AC1")
    @Test
    void 設備ごとに段取順で並び_確定前のロットは出ない() throws Exception {
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, ロット + "-B", "計画", 初日);
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, ロット + "-A", "指示済", 初日);

        String 欄 = 設備の欄(初日, "PRESS");

        assertThat(欄).contains("製品 " + 目印, "プレス加工", "着手できる").doesNotContain(ロット + "-B");
        assertThat(欄.indexOf("<td>" + ロット + "</td>")).isPositive().isLessThan(欄.indexOf(ロット + "-A"));
        assertThat(設備の欄(初日.plusDays(1), "ASM")).contains("前工程未完了").doesNotContain("href=");
    }

    @Tag("US-20-AC3")
    @Test
    void 使用金型と前工程の状態を出し_設備で絞り込める() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO "金型マスタ" ("金型コード", "金型名", "作成者", "更新者") VALUES (?, ?, 'test', 'test')""",
                "D-" + 目印, "金型 " + 目印);
        jdbcTemplate.update("""
                UPDATE "工程表" SET "金型コード" = ? WHERE "品目コード" = ? AND "工程コード" = 'PRESS'""",
                "D-" + 目印, 目印);

        assertThat(設備の欄(初日, "PRESS")).contains("<td>金型 " + 目印 + "</td>", "<td>なし</td>");
        assertThat(設備の欄(初日.plusDays(1), "ASM")).contains("<td>前工程未完了</td>");
        String 絞り込み = 画面(指示の画面 + 初日 + "?machine=" + 目印 + "-PRESS");
        assertThat(絞り込み).contains("aria-label=\"" + 目印 + "-PRESS\"");
        assertThat(画面(指示の画面 + 初日 + "?machine=none")).doesNotContain("<section");
    }

    @Tag("US-22-AC1")
    @Tag("US-22-AC3")
    @Tag("US-23-AC3")
    @Test
    void 最初の版の後で計画に載った工程は_変更として目立たせる() throws Exception {
        String 後から = ロット + "-C";
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, 後から, "指示済", 初日);
        版を足す(1, ロット);
        版を足す(2, ロット, 後から);

        assertThat(設備の欄(初日, "PRESS")).contains(後から + "（変更）", "class=\"changed\"")
                .doesNotContain(ロット + "（変更）");
        assertThat(画面(指示の画面 + 初日 + "/print?week=1")).contains("第 2 版（", "に確定）", "（変更）");
    }

    private void 版を足す(int 版, String... ロット番号) {
        Long 計画 = jdbcTemplate.queryForObject("""
                INSERT INTO "生産計画データ" ("対象週開始日", "版番号", "確定日時", "作成者", "更新者")
                VALUES (?, ?, now(), 'test', 'test') RETURNING "ID\"""",
                Long.class, 初日, 版);
        for (String 番号 : ロット番号) {
            jdbcTemplate.update("""
                    INSERT INTO "計画版明細データ" ("計画ID", "作業指示明細ID", "作業指示番号", "作業指示数",
                        "設備コード", "予定日", "段取順", "作成者", "更新者")
                    SELECT ?, "ID", "作業指示番号", 100, "設備コード", "予定日", "段取順", 'test', 'test'
                    FROM "作業指示明細データ" WHERE "作業指示番号" = ?""", 計画, 番号);
        }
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
    void 段取時間の欄は_段取のある設備だけに出る() throws Exception {
        assertThat(画面(実績の画面(1))).contains("name=\"setup\"", "name=\"quantity\"", "担当 " + 目印, "100 個");
        登録する(1, "100", "0");
        assertThat(画面(実績の画面(2))).contains("name=\"quantity\"").doesNotContain("name=\"setup\"");
    }

    @Tag("US-20-AC2")
    @Tag("US-23-AC2")
    @Test
    void 段取の有無は_工程ではなく_設備の設定で決まる() throws Exception {
        段取の有無を変える("PRESS", false);
        段取の有無を変える("ASM", true);

        assertThat(画面(実績の画面(1))).doesNotContain("name=\"setup\"");
        登録する(1, "100", "30").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("段取時間は、段取のある設備だけに入力できます")));
        登録する(1, "100", null);
        assertThat(画面(実績の画面(2))).contains("name=\"setup\"");
        登録する(2, "100", "15");
        assertThat(実績()).containsExactly("1 1 完了 100 WK-" + 目印 + " admin", "2 1 完了 100 15 WK-" + 目印 + " admin");
    }

    private void 段取の有無を変える(String 工程, boolean あり) {
        assertThat(jdbcTemplate.update("""
                UPDATE "設備マスタ" SET "段取あり" = ? WHERE "設備コード" =
                (SELECT "設備コード" FROM "作業指示明細データ" WHERE "作業指示番号" = ? AND "工程コード" = ?)""",
                あり, ロット, 工程)).isEqualTo(1);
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
    void 完了した工程を開くと登録した内容が出て_別の要求の二度目は断る() throws Exception {
        登録する(1, "100", "30");

        assertThat(画面(実績の画面(1))).contains("担当 " + 目印, "30 分", "PR-").doesNotContain("name=\"quantity\"");
        登録する(1, "100", "30").andExpect(status().isConflict())
                .andExpect(content().string(containsString("この工程の完了は、すでに登録されています")))
                .andExpect(content().string(containsString("PR-")));
        assertThat(実績()).hasSize(1);
    }

    @ParameterizedTest
    @CsvSource(textBlock = """
            '', 30, 加工数は、0〜999,999 の整数で入力してください
            99, 30, 不足の理由を選んで登録してください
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

        登録する(2, "100", null, 要求).andExpect(status().isConflict())
                .andExpect(content().string(containsString(違う内容の知らせ)));
        assertThat(実績()).hasSize(1);
        assertThat(状態()).isEqualTo("仕掛 2 admin");
    }

    @Test
    void 同じ要求を送り直すと_一度目と同じ知らせを返し_記録を増やさない() throws Exception {
        String 要求 = UUID.randomUUID().toString();
        String 知らせ = ロット + " のプレス加工を、100 個で完了しました。";

        登録する(1, "100", "30", 要求).andExpect(redirectedUrl(指示の画面 + 初日))
                .andExpect(flash().attribute("message", 知らせ));
        登録する(1, "100", "30", 要求).andExpect(redirectedUrl(指示の画面 + 初日))
                .andExpect(flash().attribute("message", 知らせ));

        assertThat(実績()).hasSize(1);
        assertThat(状態()).isEqualTo("仕掛 2 admin");
    }

    @Test
    void 仕上完了の後や_担当者を止めた後に届いた再送も_一度目の結果を返す() throws Exception {
        String 要求 = UUID.randomUUID().toString();
        登録する(1, "100", "30", 要求);
        登録する(2, "100", null);
        登録する(3, "100", null);
        jdbcTemplate.update("""
                UPDATE "担当者マスタ" SET "適用停止日" = CURRENT_DATE - 1 WHERE "担当者コード" = ?""", "WK-" + 目印);

        登録する(1, "100", "30", 要求).andExpect(redirectedUrl(指示の画面 + 初日));

        assertThat(実績()).hasSize(3);
        assertThat(状態()).isEqualTo("仕上完了 4 admin");
    }

    @ParameterizedTest
    @CsvSource({"99, 30", "100, 20", "100, ''"})
    void 同じ番号で違う内容が届いたら断り_一度目の実績を示す(String 数, String 段取) throws Exception {
        String 要求 = UUID.randomUUID().toString();
        登録する(1, "100", "30", 要求);

        登録する(1, 数, 段取, 要求).andExpect(status().isConflict())
                .andExpect(content().string(containsString(違う内容の知らせ)))
                .andExpect(content().string(containsString("30 分")));
        assertThat(実績()).containsExactly("1 1 完了 100 30 WK-" + 目印 + " admin");
        assertThat(状態()).isEqualTo("仕掛 2 admin");
    }

    /** ほかのロットの登録が、同じ番号でまだ確定していないときに届いた場合。一意制約で見つける。 */
    @Test
    void 同じ番号の要求が別のロットに同時に届いたら_後の方を断る() throws SQLException {
        UUID 要求 = UUID.randomUUID();
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, ロット + "-B", "指示済", 初日);
        try (ExecutorService 並行 = Executors.newSingleThreadExecutor();
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 文 = 先客.prepareStatement("""
                        INSERT INTO "工程実績データ" (
                          "実績番号", "作業指示番号", "工順", "実績連番", "実績区分", "加工数", "段取時間", "発生日時",
                          "入力日時", "担当者コード", "確定要求ID", "作成者", "更新者")
                        VALUES (?, ?, 1, 1, '完了', 100, 30, now(), now(), ?, ?, 'test', 'test')""")) {
            先客.setAutoCommit(false);
            文.setString(1, "PR-" + 目印);
            文.setString(2, ロット + "-B");
            文.setString(3, "WK-" + 目印);
            文.setObject(4, 要求);
            文.executeUpdate();
            CompletableFuture<String> 後の登録 = CompletableFuture
                    .supplyAsync(() -> プレス加工を終える(要求),
                            new DelegatingSecurityContextExecutor(並行, TestSecurityContextHolder.getContext()))
                    .exceptionally(生産指示と実績Test::断った理由);
            await().untilAsserted(() -> assertThat(待っている処理の数()).isEqualTo(1));
            先客.commit();
            assertThat(後の登録.join()).isEqualTo(違う内容の知らせ);
        }
        assertThat(実績()).isEmpty();
        assertThat(状態()).isEqualTo("指示済 1 test");
    }

    @Test
    void 同じ要求が同時に届いても_どちらも成功し_実績は一つだけ残る() throws SQLException {
        UUID 要求 = UUID.randomUUID();

        assertThat(同時に登録する(() -> プレス加工を終える(要求))).containsExactly("登録した", "登録した");
        assertThat(実績()).hasSize(1);
        assertThat(状態()).isEqualTo("仕掛 2 admin");
    }

    @Test
    void 別の要求が同時に届いたら_実績は一つだけ残る() throws SQLException {
        assertThat(同時に登録する(() -> プレス加工を終える(UUID.randomUUID())))
                .containsExactlyInAnyOrder("登録した", "この工程の完了は、すでに登録されています");
        assertThat(実績()).hasSize(1);
        assertThat(状態()).isEqualTo("仕掛 2 admin");
    }

    /** ロットを先に押さえておき、2 人が待つ形にそろえてから放す。 */
    private List<String> 同時に登録する(Supplier<String> 登録の操作) throws SQLException {
        try (ExecutorService 並行 = Executors.newFixedThreadPool(2);
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 文 = 先客.prepareStatement("""
                        SELECT 1 FROM "作業指示データ" WHERE "作業指示番号" = ? FOR UPDATE""")) {
            先客.setAutoCommit(false);
            文.setString(1, ロット);
            文.execute();
            Executor ログインしたまま = new DelegatingSecurityContextExecutor(並行, TestSecurityContextHolder.getContext());
            List<CompletableFuture<String>> 作業 = Stream.generate(() -> CompletableFuture
                    .supplyAsync(登録の操作, ログインしたまま)
                    .exceptionally(生産指示と実績Test::断った理由)).limit(2).toList();
            await().untilAsserted(() -> assertThat(待っている処理の数()).isEqualTo(2));
            先客.rollback();
            return 作業.stream().map(CompletableFuture::join).toList();
        }
    }

    @Tag("US-22-AC4")
    @Test
    @WithAnonymousUser
    void 未ログインでは開くことも登録することもできない() throws Exception {
        for (String 先 : List.of("/work-instructions", 指示の画面 + 初日, 実績の画面(1))) {
            mvc.perform(get(先)).andExpect(redirectedUrl("/login"));
        }
        登録する(1, "100", "30").andExpect(redirectedUrl("/login"));
        assertThat(実績()).isEmpty();
    }

    private String プレス加工を終える(UUID 要求) {
        登録.完了する(new ロット番号(ロット), 1, new 完了の内容(new 加工数(100), new 段取時間(30),
                new 担当者コード("WK-" + 目印), new 確定要求ID(要求)), new 完了の受け付け方(false, null));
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

    @Tag("US-24-AC1")
    @Test
    void 予定より多い加工数は_確認にチェックを付けると登録でき_次の工程の予定の数になる() throws Exception {
        登録する(1, "101", "30").andExpect(status().isUnprocessableContent()).andExpect(content().string(allOf(
                containsString("1 個多くなっています"), containsString("name=\"acceptOver\""))));
        assertThat(実績()).isEmpty();

        mvc.perform(post(実績の画面(1)).with(csrf()).param("request", UUID.randomUUID().toString())
                .param("quantity", "101").param("setup", "30").param("worker", "WK-" + 目印)
                .param("acceptOver", "true")).andExpect(status().is3xxRedirection());

        assertThat(実績()).hasSize(1);
        assertThat(画面(実績の画面(2))).contains("<dd>101 個</dd>").doesNotContain("acceptOver");
    }

    @Tag("US-24-AC2")
    @Test
    void 着手を記録すると仕掛になり_二度目は断り_同じ要求の送り直しは受け流す() throws Exception {
        String 要求 = UUID.randomUUID().toString();

        着手する(要求).andExpect(redirectedUrl(指示の画面 + 初日));
        着手する(要求).andExpect(redirectedUrl(指示の画面 + 初日));
        着手する(UUID.randomUUID().toString()).andExpect(status().isConflict())
                .andExpect(content().string(containsString("この工程の着手は、すでに記録されています")));

        assertThat(画面(指示の画面 + 初日)).contains("仕掛");
        assertThat(画面(実績の画面(1))).contains("name=\"quantity\"").doesNotContain("着手だけ記録する");
        登録する(1, "100", "30").andExpect(status().is3xxRedirection());
    }

    @Tag("US-18-AC2")
    @Test
    void 理由を選んで少ない数を登録すると_一部完了と残りの数を示し_次の工程はその数を予定にする() throws Exception {
        登録する(1, "90", "30").andExpect(status().isUnprocessableContent()).andExpect(content().string(allOf(
                containsString("10 個少なくなっています"), containsString("name=\"reason\""))));

        mvc.perform(post(実績の画面(1)).with(csrf()).param("request", UUID.randomUUID().toString())
                .param("quantity", "90").param("setup", "30").param("worker", "WK-" + 目印)
                .param("reason", "材料不足")).andExpect(status().is3xxRedirection());

        assertThat(画面(指示の画面 + 初日)).contains("一部完了（残り 10 個）");
        assertThat(画面(実績の画面(2))).contains("<dd>90 個</dd>");
        assertThat(画面(指示の画面 + 初日.plusDays(1))).contains("90（ロット 100）", "一部完了（90 個）");

        var 生産管理課 = user("planner").roles("生産管理課");
        assertThat(mvc.perform(get("/production-plans/" + 初日).with(生産管理課)).andReturn().getResponse()
                .getContentAsString()).contains("一部完了のロット", ロット + " の残りを取り消す", "（完了）");
        mvc.perform(post("/production-lots/{番号}/schedule", ロット).with(csrf()).with(生産管理課)
                .param("week", 初日.toString()).param("version", "1")
                .param("date", "", "", "").param("machine", "", "", "").param("order", "", "", ""))
                .andExpect(content().string(containsString("完了した工程の予定は、変えられません")));
        String 版 = jdbcTemplate.queryForObject("""
                SELECT CAST("バージョン" AS VARCHAR) FROM "作業指示データ" WHERE "作業指示番号" = ?""", String.class, ロット);

        残りを別のロットに分ける(版);

        assertThat(jdbcTemplate.queryForObject("""
                SELECT CAST(CAST("作業指示数" AS INTEGER) AS VARCHAR) FROM "作業指示データ" WHERE "作業指示番号" = ?""",
                String.class, ロット)).isEqualTo("90");
        assertThat(画面(指示の画面 + 初日)).doesNotContain("一部完了（残り");
    }

    @Test
    void 残りを同じロットで続行すると_追加の完了を受け_次の工程の予定は合計になる() throws Exception {
        mvc.perform(post(実績の画面(1)).with(csrf()).param("request", UUID.randomUUID().toString())
                .param("quantity", "90").param("setup", "30").param("worker", "WK-" + 目印)
                .param("reason", "材料不足")).andExpect(status().is3xxRedirection());

        残りを続行する().andExpect(flash().attribute("message", containsString(ロット + " の残りを続行します")));

        assertThat(画面(指示の画面 + 初日)).contains("続行中（残り 10 個）");
        assertThat(画面(実績の画面(2))).contains("前の工程が完了していないので、登録できません");
        残りを続行する().andExpect(flash().attribute("error", containsString("続行できません")));

        登録する(1, "10", "5").andExpect(status().is3xxRedirection());

        assertThat(画面(実績の画面(2))).contains("<dd>100 個</dd>");
        assertThat(画面(指示の画面 + 初日)).doesNotContain("続行中", "一部完了（残り");
        assertThat(状態()).startsWith("仕掛");
    }

    private ResultActions 残りを続行する() throws Exception {
        String 版 = jdbcTemplate.queryForObject("""
                SELECT CAST("バージョン" AS VARCHAR) FROM "作業指示データ" WHERE "作業指示番号" = ?""", String.class, ロット);
        return mvc.perform(post("/production-lots/{番号}/remainder-continue", ロット).with(csrf())
                .with(user("planner").roles("生産管理課")).param("week", 初日.toString()).param("version", 版));
    }

    private void 残りを別のロットに分ける(String 版) throws Exception {
        var 生産管理課 = user("planner").roles("生産管理課");
        mvc.perform(post("/production-lots/{番号}/remainder-split", ロット).with(csrf()).with(生産管理課)
                .param("week", 初日.toString()).param("version", 版))
                .andExpect(flash().attribute("message", containsString(ロット + " の残りを ")));
        mvc.perform(post("/production-lots/{番号}/remainder-split", ロット).with(csrf()).with(生産管理課)
                .param("week", 初日.toString()).param("version", 版))
                .andExpect(flash().attribute("error", containsString("他の人が先に更新しました")));
        assertThat(jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', CAST("作業指示数" AS INTEGER), "ステータス") FROM "作業指示データ"
                WHERE "持越元作業指示番号" = ?""", String.class, ロット)).containsExactly("10 計画");
    }

    @Test
    void 良品が0個の工程は_理由を選んで完了でき_次の工程へ進めず_残りを取り消すとロットが取消になる() throws Exception {
        登録する(1, "0", "0").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("name=\"reason\"")));
        良品なしで完了する(1, "0").andExpect(status().is3xxRedirection());

        assertThat(ロットの状態()).isEqualTo("仕掛");
        assertThat(画面("/production-plans/" + 初日)).contains(ロット + " の残りを取り消す")
                .doesNotContain(ロット + " の残りを別のロットに分ける");
        登録する(2, "10", null).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("前の工程が完了していないので")));
        残りを取り消す().andExpect(status().is3xxRedirection());
        assertThat(ロットの状態()).isEqualTo("取消");
    }

    @Test
    void 最後の工程の0個は検査に回さず_数を訂正すると仕上完了になる() throws Exception {
        登録する(1, "100", "0");
        登録する(2, "100", null);
        良品なしで完了する(3, null).andExpect(status().is3xxRedirection());
        assertThat(ロットの状態()).isEqualTo("仕掛");

        mvc.perform(post(実績の画面(3) + "/corrections/" + 実績番号(3)).with(csrf())
                .param("request", UUID.randomUUID().toString()).param("quantity", "100")
                .param("worker", "WK-" + 目印).param("correction", "数え違い"))
                .andExpect(status().is3xxRedirection());

        assertThat(ロットの状態()).isEqualTo("仕上完了");
    }

    @Test
    void 誤った着手は取り消せて_ロットは指示済に戻り_もう一度着手できる() throws Exception {
        着手する(UUID.randomUUID().toString()).andExpect(status().is3xxRedirection());
        assertThat(画面(実績の画面(1))).contains("着手を取り消す");

        着手を取り消す().andExpect(status().is3xxRedirection());

        assertThat(ロットの状態()).isEqualTo("指示済");
        着手を取り消す().andExpect(flash().attribute("error", "この工程には、取り消せる着手がありません"));
        着手する(UUID.randomUUID().toString()).andExpect(status().is3xxRedirection());
        assertThat(ロットの状態()).isEqualTo("仕掛");
    }

    private ResultActions 着手を取り消す() throws Exception {
        return mvc.perform(post(実績の画面(1) + "/start-cancel").with(csrf())
                .param("request", UUID.randomUUID().toString()).param("worker", "WK-" + 目印));
    }

    private ResultActions 良品なしで完了する(int 工順, String 段取) throws Exception {
        var 送信 = post(実績の画面(工順)).with(csrf()).param("request", UUID.randomUUID().toString())
                .param("quantity", "0").param("reason", "不良").param("worker", "WK-" + 目印);
        return mvc.perform(段取 == null ? 送信 : 送信.param("setup", 段取));
    }

    private ResultActions 残りを取り消す() throws Exception {
        String 版 = jdbcTemplate.queryForObject("""
                SELECT CAST("バージョン" AS VARCHAR) FROM "作業指示データ" WHERE "作業指示番号" = ?""", String.class, ロット);
        return mvc.perform(post("/production-lots/{番号}/remainder-cancel", ロット).with(csrf())
                .with(user("planner").roles("生産管理課")).param("week", 初日.toString()).param("version", 版));
    }

    private String ロットの状態() {
        return jdbcTemplate.queryForObject("""
                SELECT CAST("ステータス" AS VARCHAR) FROM "作業指示データ" WHERE "作業指示番号" = ?""", String.class, ロット);
    }

    private ResultActions 着手する(String 要求) throws Exception {
        return mvc.perform(post(実績の画面(1) + "/start").with(csrf())
                .param("request", 要求).param("worker", "WK-" + 目印));
    }

    private ResultActions 登録する(int 工順, String 数, String 段取) throws Exception {
        return 登録する(工順, 数, 段取, UUID.randomUUID().toString());
    }

    private ResultActions 登録する(int 工順, String 数, String 段取, String 要求) throws Exception {
        var 送信 = post(実績の画面(工順)).with(csrf())
                .param("request", 要求).param("quantity", 数).param("worker", "WK-" + 目印);
        return mvc.perform(段取 == null ? 送信 : 送信.param("setup", 段取));
    }

    @Tag("US-38-AC2")
    @Test
    void 当日の実績は製造課が訂正でき_前の値が残り_出来高が変わる() throws Exception {
        登録する(1, "100", "0");
        String 元 = 実績番号(1);

        訂正する(元, "90", "", "数え違い", "製造課").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("name=\"reason\"")));
        訂正する(元, "90", "材料不足", "数え違い", "製造課").andExpect(redirectedUrl(実績の画面(1)));

        assertThat(jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "加工数"::int, COALESCE("訂正理由", '-'), "作成者") FROM "工程実績データ"
                WHERE "作業指示番号" = ? AND "工順" = 1 AND "実績区分" = '完了' ORDER BY "ID\"""", String.class, ロット))
                .containsExactly("100 - admin", "90 数え違い admin");
        assertThat(jdbcTemplate.queryForList("""
                SELECT "加工数"::int FROM "現行工程実績" WHERE "作業指示番号" = ? AND "工順" = 1""", Integer.class, ロット))
                .containsExactly(90);
        assertThat(jdbcTemplate.queryForList("""
                SELECT "備考" FROM "監査ログデータ" WHERE "テーブル名" = '工程実績データ' AND "備考" LIKE ?""",
                String.class, ロット + "%")).containsExactly(ロット + " 工順 1 を 100 個から 90 個に訂正");
        assertThat(mvc.perform(get(実績の画面(1))).andReturn().getResponse().getContentAsString())
                .contains("訂正済", "数え違い", "90 個");
        訂正する(元, "80", "材料不足", "二度目", "製造課").andExpect(status().isConflict())
                .andExpect(content().string(containsString("この実績は、すでに訂正されています")));
        // 画面はテストで共有するので、一部完了を残さない。
        訂正する(実績番号(1), "100", "", "元に戻す", "製造課").andExpect(redirectedUrl(実績の画面(1)));
    }

    @Test
    void 後の工程の完了より少ない数には訂正できず_後の工程から先に直す() throws Exception {
        登録する(1, "100", "0");
        登録する(2, "100", "");
        String 最初の実績 = 実績番号(1);

        訂正する(最初の実績, "90", "材料不足", "数え違い", "製造課").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(
                        "後の工程が 100 個で完了しているので、それより少なくは訂正できません。後の工程から先に訂正してください")));
        assertThat(jdbcTemplate.queryForList("""
                SELECT "加工数"::int FROM "現行工程実績" WHERE "作業指示番号" = ? AND "工順" = 1""", Integer.class, ロット))
                .containsExactly(100);
    }

    @Test
    void 前の日の実績は生産管理課だけが訂正でき_理由がないと断る() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO "工程実績データ" ("実績番号", "作業指示番号", "工順", "実績連番", "実績区分", "加工数", "段取時間",
                                              "発生日時", "入力日時", "担当者コード", "確定要求ID", "作成者", "更新者")
                VALUES (?, ?, 1, 1, '完了', 100, 0, now() - INTERVAL '2 day', now() - INTERVAL '2 day', ?,
                        gen_random_uuid(), 'test', 'test')""", "OLD-" + 目印, ロット, "WK-" + 目印);
        jdbcTemplate.update("""
                UPDATE "作業指示データ" SET "ステータス" = '仕掛' WHERE "作業指示番号" = ?""", ロット);
        String 元 = 実績番号(1);

        訂正する(元, "100", "", "担当の入力違い", "製造課").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("前の日の実績は、生産管理課だけが訂正できます")));
        訂正する(元, "100", "", " ", "生産管理課").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("訂正の理由を、200 文字までで入力してください")));
        訂正する(元, "101", "", "数え直し", "生産管理課").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("name=\"acceptOver\"")));
        訂正する(元, "100", "", "担当の入力違い", "生産管理課").andExpect(redirectedUrl(実績の画面(1)));
    }

    @Test
    void 紙で続けた分は_生産管理課だけが作業日時を指定して後から入れられる() throws Exception {
        String 昨日 = LocalDate.now().minusDays(1) + "T17:30";

        後から入れる(昨日, "製造課").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("作業日・時刻を入れられるのは、生産管理課だけです")));
        後から入れる(LocalDate.now().plusDays(1) + "T08:00", "生産管理課").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("作業日・時刻は、いまより前にしてください")));
        後から入れる("きのう", "生産管理課").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("作業日・時刻を、日付と時刻で入力してください")));
        assertThat(実績()).isEmpty();
        後から入れる(昨日, "生産管理課").andExpect(status().is3xxRedirection());

        assertThat(jdbcTemplate.queryForObject("""
                SELECT "発生日時" < "入力日時" AND CAST("発生日時" AS DATE) = ? FROM "工程実績データ"
                WHERE "作業指示番号" = ? AND "工順" = 1""", Boolean.class, LocalDate.now().minusDays(1), ロット))
                .isTrue();
        assertThat(画面(実績の画面(1))).contains("後入力", " 17:30");
        assertThat(mvc.perform(get(実績の画面(2)).with(user("p").roles("生産管理課"))).andReturn().getResponse()
                .getContentAsString()).contains("name=\"workedAt\"");
        assertThat(mvc.perform(get(実績の画面(2)).with(user("w").roles("製造課"))).andReturn().getResponse()
                .getContentAsString()).doesNotContain("name=\"workedAt\"");
    }

    private ResultActions 後から入れる(String 作業日時, String 役割) throws Exception {
        return mvc.perform(post(実績の画面(1)).with(csrf()).with(user("admin").roles(役割))
                .param("request", UUID.randomUUID().toString()).param("quantity", "100").param("setup", "30")
                .param("worker", "WK-" + 目印).param("workedAt", 作業日時));
    }

    @Test
    void 今日の生産指示には_前の日までに終わっていない工程も並べる() throws Exception {
        String 残り = 目印 + "-OLD";
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 残り, LocalDate.of(2020, 1, 6));

        assertThat(画面(指示の画面 + LocalDate.now())).contains("前の日までの残り", "LT-" + 残り, "2020-01-06");
        assertThat(画面(指示の画面 + 初日)).doesNotContain("前の日までの残り");
    }

    private String 実績番号(int 工順) {
        return jdbcTemplate.queryForObject("""
                SELECT "実績番号" FROM "現行工程実績" WHERE "作業指示番号" = ? AND "工順" = ? AND "実績区分" = '完了'""",
                String.class, ロット, 工順);
    }

    private ResultActions 訂正する(String 元, String 数, String 不足理由, String 理由, String 役割)
            throws Exception {
        String 先 = 実績の画面(1) + "/corrections/" + 元;
        mvc.perform(get(先).with(user("admin").roles(役割))).andExpect(status().isOk());
        return mvc.perform(post(先).with(csrf()).with(user("admin").roles(役割))
                .param("request", UUID.randomUUID().toString()).param("quantity", 数).param("setup", "0")
                .param("worker", "WK-" + 目印).param("reason", 不足理由).param("correction", 理由));
    }

    @Test
    void 生産指示書は_設備と日を指定して出し_1週分は版と確定日時を印字する() throws Exception {
        assertThat(画面(指示の画面 + 初日)).contains("生産指示書を印刷する", "全設備・1 週分を印刷する");
        assertThat(画面(指示の画面 + 初日 + "/print?machine=" + 目印 + "-PRESS"))
                .contains("生産指示書 " + 初日, "<th scope=\"col\">使用金型</th>", ロット, "id=\"print\"")
                .doesNotContain(目印 + "-ASM");
        assertThat(画面(指示の画面 + 初日 + "/print?week=1"))
                .contains(目印 + "-PRESS", 目印 + "-ASM", 初日.plusDays(1).toString());
        assertThat(画面(指示の画面 + 初日.minusWeeks(30) + "/print")).contains("印刷する生産指示は、ありません");
        assertThat(mvc.perform(get("/js/print.js")).andReturn().getResponse().getStatus()).isEqualTo(200);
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
