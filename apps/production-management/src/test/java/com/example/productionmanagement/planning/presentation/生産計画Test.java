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
import com.example.productionmanagement.database.設備の用意;
import com.example.productionmanagement.database.顧客の用意;
import com.example.productionmanagement.planning.application.計画の確定;
import com.example.productionmanagement.planning.domain.対象週;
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
import java.util.concurrent.atomic.AtomicInteger;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** ロットに予定日と設備を決め、週の計画を確定する（US-14〜17、S-06）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "生産管理課")
class 生産計画Test {

    private static final AtomicInteger 使った週 = new AtomicInteger();

    /** DB は共有なので、テストごとに別の週、製品、設備を使う。 */
    private final LocalDate 月曜 = LocalDate.of(2030, 1, 7).plusWeeks(使った週.getAndIncrement());
    private final String 画面 = "/production-plans/" + 月曜;
    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private final String ロット = "LT-" + 目印 + "-1";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 計画の確定 確定;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 予定のないロットを用意する() {
        設備の用意.工程ごとの設備(jdbcTemplate, 目印);
        顧客の用意.月次依頼の顧客(jdbcTemplate, "C-" + 目印, "顧客", "倉庫");
        jdbcTemplate.update("""
                INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "作成者", "更新者")
                VALUES (?, ?, '製品', 'プレス加工製品', 'アルミ', 'PCS', 'test', 'test')""", "P-" + 目印, "製品 " + 目印);
        jdbcTemplate.update("""
                INSERT INTO "受注データ" ("受注番号", "取引先コード", "受注日", "発注方式", "作成者", "更新者")
                VALUES (?, ?, ?, '月次依頼', 'test', 'test')""", "SO-" + 目印, "C-" + 目印, 月曜);
        ロットを足す(ロット, 1);
    }

    @Test
    void 今週の計画を開き_前後の週へ移れる() throws Exception {
        LocalDate 今週 = new 対象週(LocalDate.now(ZoneId.of("Asia/Tokyo"))).開始日();

        mvc.perform(get("/production-plans")).andExpect(redirectedUrl("/production-plans/" + 今週));
        mvc.perform(get("/production-plans/" + 月曜.plusDays(3))).andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("href=\"/production-plans/" + 月曜.minusWeeks(1) + "\""),
                        containsString("href=\"/production-plans/" + 月曜.plusWeeks(1) + "\""))));
        mvc.perform(get("/")).andExpect(content().string(containsString("href=\"/production-plans\"")));
    }

    @ParameterizedTest
    @CsvSource({"1999-12-31", "2100-01-01", "+999999999-12-31"})
    void 扱わない週は見つからない(String 週) throws Exception {
        mvc.perform(get("/production-plans/{週}", 週)).andExpect(status().isNotFound());
    }

    @Test
    void 予定のないロットは_どの週にも出て_工程に合う設備だけを選べる() throws Exception {
        String 本文 = ロットの欄(ロット);

        assertThat(本文).contains("製品 " + 目印, "100 個", "SO-" + 目印, "予定なし");
        assertThat(本文.split("aria-label=\"" + ロット + " プレス加工の設備\"")[1].split("</select>")[0])
                .contains(目印 + "-PRESS").doesNotContain(目印 + "-ASM", 目印 + "-FINISH");
    }

    @Test
    void 予定のないロットが残っていれば_確定の前に知らせる() throws Exception {
        mvc.perform(get(画面)).andExpect(content().string(allOf(
                containsString("件あります。確定しても、生産指示には出ません"),
                containsString("src=\"/js/unsaved.js\""))));
    }

    @Tag("US-14-AC1")
    @Test
    void 無効な設備は選べないが_割り当ててあるロットでは残り_日を変えられる() throws Exception {
        ロットを足す("LT-" + 目印 + "-2", 2);
        予定する(ロット, 1, 0, 1, 2);
        jdbcTemplate.update("UPDATE \"設備マスタ\" SET \"適用停止日\" = ? WHERE \"設備コード\" = ?", 月曜, 目印 + "-PRESS");

        assertThat(ロットの欄(ロット)).contains("設備 " + 目印 + " PRESS（無効）");
        assertThat(ロットの欄("LT-" + 目印 + "-2")).doesNotContain(目印 + "-PRESS");
        予定する(ロット, 2, 1, 1, 2).andExpect(redirectedUrl(画面));
        mvc.perform(予定の要求("LT-" + 目印 + "-2", "1", 月曜.toString(), 目印 + "-PRESS", ""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("プレス加工の設備を選び直してください")));
        確定する().andExpect(redirectedUrl(画面));
        assertThat(状態(ロット)).startsWith("指示済");
    }

    @Tag("US-16-AC3")
    @Test
    void 三つの工程の予定を保存する() throws Exception {
        MvcResult 結果 = 予定する(ロット, 1, 0, 1, 2).andExpect(redirectedUrl(画面)).andReturn();

        mvc.perform(get(画面).flashAttrs(結果.getFlashMap()))
                .andExpect(content().string(containsString(ロット + " の予定を保存しました")));
        assertThat(予定(ロット)).containsExactly(
                月曜 + " " + 目印 + "-PRESS 1 2 admin", 月曜.plusDays(1) + " " + 目印 + "-ASM 1 2 admin",
                月曜.plusDays(2) + " " + 目印 + "-FINISH 1 2 admin");
        assertThat(状態(ロット)).isEqualTo("計画 2 admin");
        assertThat(ロットの欄(ロット)).contains("value=\"" + 月曜 + "\"").doesNotContain("予定なし");
        mvc.perform(get("/production-plans/" + 月曜.plusWeeks(1)))
                .andExpect(content().string(containsString("持ち越しロット")));
    }

    @Test
    void 段取順を空けると_同じ設備と日の最後に付き_同じ順番は断る() throws Exception {
        ロットを足す("LT-" + 目印 + "-2", 2);
        ロットを足す("LT-" + 目印 + "-3", 3);
        予定する(ロット, 1, 0, 1, 2);
        予定する("LT-" + 目印 + "-2", 1, 0, 1, 2);

        assertThat(予定("LT-" + 目印 + "-2").getFirst()).isEqualTo(月曜 + " " + 目印 + "-PRESS 2 2 admin");
        mvc.perform(予定の要求("LT-" + 目印 + "-3", "1", 月曜.toString(), 目印 + "-PRESS", "2"))
                .andExpect(status().isUnprocessableContent()).andExpect(content().string(
                        containsString("同じ設備、同じ日に、同じ段取順のロットがあります。段取順を変えるか、空にしてください")));
        assertThat(状態("LT-" + 目印 + "-3")).isEqualTo("計画 1 test");
    }

    @Test
    void 断ったときは_入力した値を残す() throws Exception {
        String 本文 = 予定する(ロット, 1, 2, 1, 3).andExpect(status().isUnprocessableContent())
                .andReturn().getResponse().getContentAsString();

        assertThat(本文).contains("製品部品組付の予定日は、プレス加工の予定日より前にできません");
        assertThat(欄を切り出す(本文, ロット)).contains("value=\"" + 月曜.plusDays(2) + "\"", "value=\"" + 月曜.plusDays(1) + "\"");
        assertThat(予定(ロット)).allMatch(行 -> 行.endsWith("1 test"));
    }

    @ParameterizedTest
    @CsvSource(textBlock = """
            1, 2030-13-01, '', '', 予定日は日付で入力してください
            1, '', '', 1, 段取順は、予定日と設備を決めてから入力してください
            1, 2030-01-07, '', x, 段取順は 1〜999 の整数で入力してください
            1, 2030-01-07, なし, '', プレス加工の設備を選び直してください
            x, '', '', '', 画面を開き直して
            9, '', '', '', 他の人が先に更新しました
            """)
    void 誤った入力は_理由を出して断る(String バージョン, String 日, String 設備, String 段取順, String 理由) throws Exception {
        mvc.perform(予定の要求(ロット, バージョン, 日, 設備, 段取順)).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)));
        assertThat(状態(ロット)).isEqualTo("計画 1 test");
    }

    @Tag("US-17-AC1")
    @Tag("US-17-AC2")
    @Test
    void 項目が送られなくても_ないロットを選んでも断る() throws Exception {
        mvc.perform(post("/production-lots/なし/schedule").with(csrf())).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("画面を開き直して、もう一度入力してください")));
        mvc.perform(post("/production-lots/なし/schedule").with(csrf()).param("version", "1"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("ロットを選び直してください")));
    }

    @Tag("US-18-AC1")
    @Tag("US-24-AC3")
    @Test
    void 確定すると第一版が残り_週のロットだけが指示済になる() throws Exception {
        String 予定なし = "LT-" + 目印 + "-2";
        ロットを足す(予定なし, 2);
        予定する(ロット, 1, 5, 6, 7);

        MvcResult 結果 = 確定する().andExpect(redirectedUrl(画面)).andReturn();

        assertThat(状態(ロット)).isEqualTo("指示済 3 admin");
        assertThat(状態(予定なし)).isEqualTo("計画 1 test");
        assertThat(版の行()).containsExactly("1 " + ロット + " 100 " + 月曜.plusDays(5) + " " + 目印 + "-PRESS 1 admin",
                "1 " + ロット + " 100 " + 月曜.plusDays(6) + " " + 目印 + "-ASM 1 admin");
        String 本文 = mvc.perform(get(画面).flashAttrs(結果.getFlashMap())).andReturn().getResponse().getContentAsString();
        assertThat(本文).contains("第 1 版を確定しました", "第 1 版</a></td>", "<td>admin</td>");
        assertThat(欄を切り出す(本文, ロット)).contains("指示済", "を取り消す", "name=\"date\"");
    }

    @Test
    void 前の週から持ち越したロットは_次の週の画面に出て_組み直して確定し直せる() throws Exception {
        予定する(ロット, 1, 0, 1, 2);
        確定する();
        String 次の週 = "/production-plans/" + 月曜.plusWeeks(1);
        assertThat(持ち越しの欄(次の週)).contains("<h3>" + ロット + "</h3>");

        予定する(ロット, 3, 7, 8, 9).andExpect(status().is3xxRedirection());

        assertThat(持ち越しの欄(次の週)).doesNotContain("<h3>" + ロット + "</h3>");
        assertThat(状態(ロット)).isEqualTo("指示済 4 admin");
        // 次の週はほかのテストが使うので、動かしたロットは取り消しておく。
        mvc.perform(post("/production-lots/{番号}/cancel", ロット).with(csrf())
                .param("week", 月曜.toString()).param("version", "4"));
    }

    private String 持ち越しの欄(String 週の画面) throws Exception {
        String 本文 = mvc.perform(get(週の画面)).andReturn().getResponse().getContentAsString();
        int 始め = 本文.indexOf("持ち越しロット</h2>");
        return 始め < 0 ? "" : 本文.substring(始め, 本文.indexOf("予定のないロット", 始め));
    }

    @Test
    void ロットを足して確定し直すと次の版になり_変わらなければ断る() throws Exception {
        予定する(ロット, 1, 0, 1, 2);
        確定する();
        確定する().andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("前の版から変わっていません")));
        ロットを足す("LT-" + 目印 + "-2", 2);
        予定する("LT-" + 目印 + "-2", 1, 3, 3, 3);

        確定する().andExpect(redirectedUrl(画面));

        assertThat(版の行()).hasSize(9).filteredOn(行 -> 行.startsWith("2 ")).hasSize(6);
        mvc.perform(get("/production-plans/" + 月曜 + "/versions/2")).andExpect(status().isOk())
                .andExpect(content().string(containsString("前の版との違い")))
                .andExpect(content().string(containsString("<td>追加</td>")));
        mvc.perform(get("/production-plans/" + 月曜)).andExpect(content().string(containsString("3 件</td>")));
        assertThat(状態(ロット)).isEqualTo("指示済 3 admin");
        assertThat(監査ログ()).containsExactly("admin 確定 成功 1 2030 ロット 1 件", "admin 確定 成功 2 2030 ロット 2 件");
    }

    @Test
    void そろわないロットや_空の週は確定できず_監査ログにも残らない() throws Exception {
        確定する().andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("この週に予定のあるロットがありません")));
        mvc.perform(予定の要求(ロット, "1", 月曜.toString(), "", ""));

        確定する().andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("予定日か設備が決まっていない工程があります: " + ロット)));
        assertThat(版の行()).isEmpty();
        assertThat(監査ログ()).isEmpty();
    }

    /** ロットを先に押さえておき、2 人が待つ形にそろえてから放す。 */
    @Test
    void 同時に確定しても_版は一つだけできる() throws Exception {
        予定する(ロット, 1, 0, 1, 2);

        assertThat(待たせてから確定する("""
                SELECT 1 FROM "作業指示データ" WHERE "作業指示番号" = ? FOR UPDATE""", ロット, 2, false))
                .containsExactlyInAnyOrder("1", "前の版から変わっていません");
        assertThat(版の行()).hasSize(3);
        assertThat(監査ログ()).hasSize(1);
    }

    @Test
    void 別のロットの版が先にできていたら_やり直してもらう() throws Exception {
        予定する(ロット, 1, 0, 1, 2);

        assertThat(待たせてから確定する("""
                INSERT INTO "生産計画データ" ("対象週開始日", "版番号", "確定日時", "作成者", "更新者")
                VALUES (CAST(? AS DATE), 1, now(), 'other', 'other')""", 月曜.toString(), 1, true))
                .containsExactly("他の人が先に確定しました。画面を開き直して、最新の内容を確かめてください");
        assertThat(状態(ロット)).isEqualTo("計画 2 admin");
        assertThat(監査ログ()).isEmpty();
    }

    @Tag("US-14-AC2")
    @Test
    @WithAnonymousUser
    void 未ログインでは開くことも変えることもできない() throws Exception {
        mvc.perform(get("/production-plans")).andExpect(redirectedUrl("/login"));
        mvc.perform(get(画面)).andExpect(redirectedUrl("/login"));
        予定する(ロット, 1, 0, 1, 2).andExpect(redirectedUrl("/login"));
        確定する().andExpect(redirectedUrl("/login"));
        assertThat(状態(ロット)).isEqualTo("計画 1 test");
    }

    private List<String> 待たせてから確定する(String 先客の操作, String 値, int 人数, boolean 先客が決める) throws SQLException {
        try (ExecutorService 並行 = Executors.newFixedThreadPool(人数);
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 文 = 先客.prepareStatement(先客の操作)) {
            先客.setAutoCommit(false);
            文.setString(1, 値);
            文.execute();
            Executor ログインしたまま = new DelegatingSecurityContextExecutor(並行, TestSecurityContextHolder.getContext());
            List<CompletableFuture<String>> 作業 = Stream.generate(() -> CompletableFuture
                    .supplyAsync(() -> String.valueOf(確定.確定する(new 対象週(月曜), false).番号().番号()), ログインしたまま)
                    .exceptionally(生産計画Test::断った理由)).limit(人数).toList();
            await().untilAsserted(() -> assertThat(待っている処理の数()).isEqualTo(人数));
            if (先客が決める) {
                先客.commit();
            }
            先客.rollback();
            return 作業.stream().map(CompletableFuture::join).toList();
        }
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

    private void ロットを足す(String 番号, int 受注行) {
        jdbcTemplate.update("""
                INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期",
                                              "納品先番号", "ステータス", "作成者", "更新者")
                VALUES (?, ?, ?, ?, 100, ?, 1, '計画済', 'test', 'test')""",
                "SO-" + 目印, 受注行, "C-" + 目印, "P-" + 目印, 月曜.plusDays(30));
        jdbcTemplate.update("""
                INSERT INTO "作業指示データ" ("作業指示番号", "作業指示日", "品目コード", "作業指示数", "場所コード", "作成者", "更新者")
                VALUES (?, ?, ?, 100, 'WH-PRODUCT', 'test', 'test')""", 番号, 月曜, "P-" + 目印);
        jdbcTemplate.update("""
                INSERT INTO "作業指示明細データ" ("作業指示番号", "工順", "工程コード", "作成者", "更新者")
                VALUES (?, 1, 'PRESS', 'test', 'test'), (?, 2, 'ASM', 'test', 'test'),
                       (?, 3, 'FINISH', 'test', 'test')""",
                番号, 番号, 番号);
        jdbcTemplate.update("""
                INSERT INTO "作業指示受注対応データ" ("作業指示番号", "受注明細ID", "対応数量", "作成者", "更新者")
                SELECT ?, "ID", 100, 'test', 'test' FROM "受注明細データ" WHERE "受注番号" = ? AND "受注行番号" = ?""",
                番号, "SO-" + 目印, 受注行);
    }

    /** 月曜から数えた日に、3 つの工程を予定する。 */
    @Tag("US-16-AC1")
    @Tag("US-16-AC2")
    @Test
    void 納期から逆算した出荷日と_工程ごとの予定日の上限を出す() throws Exception {
        jdbcTemplate.update("""
                UPDATE "納品先マスタ" SET "納品リードタイム日数" = 2 WHERE "取引先コード" = ?""", "C-" + 目印);

        assertThat(ロットの欄(ロット)).contains("出荷日 " + 月曜.plusDays(28))
                .contains("<td>" + 月曜.plusDays(28) + "</td>").doesNotContain("納期超過");

        予定する(ロット, 1, 0, 1, 20);
        assertThat(ロットの欄(ロット)).contains("<td>" + 月曜.plusDays(1) + "</td>", "<td>" + 月曜.plusDays(20) + "</td>",
                "<td>" + 月曜.plusDays(28) + "</td>");
    }

    @Tag("US-15-AC1")
    @Tag("US-15-AC2")
    @Tag("US-15-AC3")
    @Test
    void 出荷日を超える予定は保存でき_承知して確定するまで警告する() throws Exception {
        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "納期" = ? WHERE "受注番号" = ?""", 月曜.plusDays(1), "SO-" + 目印);

        予定する(ロット, 1, 0, 1, 2).andExpect(redirectedUrl(画面));

        assertThat(ロットの欄(ロット)).contains("納期超過の予定です");
        mvc.perform(get(画面)).andExpect(content().string(allOf(
                containsString("⚠ " + ロット + " は、予定が出荷日（" + 月曜.plusDays(1) + "）を超えています。"),
                containsString("納期超過を承知して確定する"))));
        mvc.perform(get("/order-balance/{product}", "P-" + 目印))
                .andExpect(content().string(containsString("⚠納期超過の予定")));
        確定する().andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(ロット + " は、予定が出荷日を超えます")));
        assertThat(状態(ロット)).startsWith("計画");

        mvc.perform(post(画面 + "/confirm").with(csrf()).param("acceptLate", "true"))
                .andExpect(redirectedUrl(画面));
        assertThat(状態(ロット)).startsWith("指示済");
    }

    @Test
    void 同じ設備と日の段取順を入れ替え_使用金型の続きが分かる() throws Exception {
        String 後のロット = "LT-" + 目印 + "-2";
        ロットを足す(後のロット, 2);
        金型を決める();
        予定する(ロット, 1, 0, 1, 2);
        予定する(後のロット, 1, 0, 1, 2);
        String 段取画面 = "/setup-orders/" + 月曜 + "?machine=" + 目印 + "-PRESS";
        String 見た並び = ロット + ":1:1," + 後のロット + ":1:2";

        mvc.perform(get(段取画面)).andExpect(content().string(allOf(
                containsString("value=\"" + 見た並び + "\""), containsString("金型 " + 目印 + "（前と同じ）"))));

        動かす(後のロット, true, 見た並び).andExpect(redirectedUrl("/setup-orders/" + 月曜 + "?machine=" + 目印 + "-PRESS"));

        assertThat(予定(後のロット).getFirst()).startsWith(月曜 + " " + 目印 + "-PRESS 1 ");
        assertThat(予定(ロット).getFirst()).startsWith(月曜 + " " + 目印 + "-PRESS 2 ");
        assertThat(状態(ロット)).isEqualTo("計画 3 admin");
        動かす(ロット, true, 見た並び).andExpect(status().isConflict())
                .andExpect(content().string(containsString("他の人が先に並びを変えました")));
        String 今の並び = 後のロット + ":1:1," + ロット + ":1:2";
        動かす(後のロット, true, 今の並び).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("これより前には動かせません")));
        動かす("なし", false, 今の並び).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("並べ替える作業を選び直してください")));
        確定する();
        mvc.perform(get(段取画面)).andExpect(content().string(containsString("確定済")));
        動かす(後のロット, false, 今の並び).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("確定した計画に載ったロットの段取順は、変えられません")));
    }

    @Tag("US-17-AC4")
    @Test
    void 設備を選ぶ前と_作業のない日は_表を出さない() throws Exception {
        mvc.perform(get("/setup-orders/" + 月曜)).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("aria-label=\"段取順\""))));
        mvc.perform(get("/setup-orders/" + 月曜 + "?machine=" + 目印 + "-PRESS"))
                .andExpect(content().string(containsString("この日のこの設備の作業は、ありません")));
        mvc.perform(get("/setup-orders/x")).andExpect(status().isNotFound());
        mvc.perform(get("/setup-orders/1999-12-31")).andExpect(status().isNotFound());
    }

    private ResultActions 動かす(String 番号, boolean 前へ, String 見た並び) throws Exception {
        return mvc.perform(post("/setup-orders/{日}", 月曜).with(csrf()).param("machine", 目印 + "-PRESS")
                .param("lot", 番号).param("sequence", "1").param("earlier", String.valueOf(前へ))
                .param("seen", 見た並び));
    }

    private void 金型を決める() {
        jdbcTemplate.update("""
                INSERT INTO "金型マスタ" ("金型コード", "金型名", "作成者", "更新者") VALUES (?, ?, 'test', 'test')""",
                "D-" + 目印, "金型 " + 目印);
        jdbcTemplate.update("""
                INSERT INTO "工程表" ("品目コード", "工順", "工程コード", "金型コード", "作成者", "更新者")
                VALUES (?, 1, 'PRESS', ?, 'test', 'test')""", "P-" + 目印, "D-" + 目印);
    }

    @Tag("US-38-AC3")
    @Test
    void 過去の版は_後で予定を変えても_確定した時点の内容を示す() throws Exception {
        予定する(ロット, 1, 0, 1, 2);
        確定する();
        String 版の画面 = "/production-plans/" + 月曜 + "/versions/1";

        mvc.perform(get("/production-plans/" + 月曜))
                .andExpect(content().string(containsString("href=\"" + 版の画面 + "\"")));
        jdbcTemplate.update("""
                UPDATE "作業指示明細データ" SET "予定日" = "予定日" + 3500 WHERE "作業指示番号" = ?""", ロット);

        mvc.perform(get(版の画面)).andExpect(status().isOk())
                .andExpect(content().string(allOf(containsString(ロット), containsString(月曜.toString()),
                        containsString(月曜.plusDays(1).toString()), containsString(目印 + "-PRESS"))));
        mvc.perform(get("/production-plans/" + 月曜 + "/versions/9")).andExpect(status().isNotFound());
    }

    private ResultActions 予定する(String 番号, int バージョン, int プレス, int 組付, int 仕上) throws Exception {
        return mvc.perform(post("/production-lots/{番号}/schedule", 番号).with(csrf())
                .param("week", 月曜.toString()).param("version", String.valueOf(バージョン))
                .param("date", 月曜.plusDays(プレス).toString(), 月曜.plusDays(組付).toString(), 月曜.plusDays(仕上).toString())
                .param("machine", 目印 + "-PRESS", 目印 + "-ASM", 目印 + "-FINISH")
                .param("order", "", "", ""));
    }

    /** プレス加工だけを入力した要求。 */
    private MockHttpServletRequestBuilder 予定の要求(
            String 番号, String バージョン, String 日, String 設備, String 段取順) {
        return post("/production-lots/{番号}/schedule", 番号).with(csrf())
                .param("week", 月曜.toString()).param("version", バージョン)
                .param("date", 日, "", "").param("machine", 設備, "", "").param("order", 段取順, "", "");
    }

    private ResultActions 確定する() throws Exception {
        return mvc.perform(post(画面 + "/confirm").with(csrf()));
    }

    private String ロットの欄(String 番号) throws Exception {
        return 欄を切り出す(mvc.perform(get(画面)).andReturn().getResponse().getContentAsString(), 番号);
    }

    private static String 欄を切り出す(String 本文, String 番号) {
        return 本文.split("<section class=\"lot\" aria-label=\"" + 番号 + "\"")[1].split("</section>")[0];
    }

    private List<String> 予定(String 番号) {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "予定日", "設備コード", "段取順", "バージョン", "更新者")
                FROM "作業指示明細データ" WHERE "作業指示番号" = ? ORDER BY "工順\"""", String.class, 番号);
    }

    private String 状態(String 番号) {
        return jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', "ステータス", "バージョン", "更新者") FROM "作業指示データ" WHERE "作業指示番号" = ?""",
                String.class, 番号);
    }

    private List<String> 版の行() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', p."版番号", d."作業指示番号", d."作業指示数"::int, d."予定日", d."設備コード",
                                 d."段取順", d."作成者")
                FROM "生産計画データ" p JOIN "計画版明細データ" d ON d."計画ID" = p."ID"
                WHERE p."対象週開始日" = ? ORDER BY p."版番号", d."作業指示明細ID\"""", String.class, 月曜);
    }

    private List<String> 監査ログ() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "ログインID", "操作", "結果", split_part("レコードID", '/', 2),
                                 left("レコードID", 4), "備考")
                FROM "監査ログデータ" WHERE "テーブル名" = '生産計画データ' AND "レコードID" LIKE ? ORDER BY "ID\"""",
                String.class, 月曜 + "/%");
    }
}
