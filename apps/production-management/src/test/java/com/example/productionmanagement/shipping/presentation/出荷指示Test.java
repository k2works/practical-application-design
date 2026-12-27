package com.example.productionmanagement.shipping.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.planning.application.在庫の引当;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.出荷待ちの用意;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.shipping.application.出荷の指示;
import com.example.productionmanagement.shipping.domain.指示の内容;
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
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

/** 引当済の受注明細に、出荷を指示する（S-12、US-29）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "生産管理課")
class 出荷指示Test {

    private static final String 一覧 = "/shipping-instructions";

    /** DB は共有なので、テストごとに別の製品、受注、ロットを使う。納期は 2039-12-28。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private final String 受注 = "SO-" + 目印;
    private final String 指示の画面 = 一覧 + "/" + 受注 + "/1";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 出荷の指示 指示;

    @Autowired
    private 受注リポジトリ 受注の保管庫;

    @Autowired
    private 在庫の引当 引当;

    @Autowired
    private TransactionTemplate 取引;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 引当済の受注明細を用意する() {
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, 目印);
        jdbcTemplate.update("""
                UPDATE "納品先マスタ" SET "納品リードタイム日数" = 2 WHERE "取引先コード" = ?""", 目印);
    }

    @Tag("US-29-AC1")
    @Test
    void 一覧には_引当済の受注明細が_出荷の期限とともに出る() throws Exception {
        assertThat(画面(一覧)).contains(受注, "製品 " + 目印, "卸売企業の倉庫", "2039-12-28", "2039-12-26");
        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "ステータス" = '計画済' WHERE "受注番号" = ?""", 受注);
        assertThat(画面(一覧)).doesNotContain(受注);
        mvc.perform(get(指示の画面)).andExpect(status().isNotFound());
    }

    @Test
    void 指示の画面には_間に合う最後の日が入っていて_未定のリードタイムは未定と出る() throws Exception {
        assertThat(画面(指示の画面)).contains("value=\"2039-12-26\"", "2 日");
        jdbcTemplate.update("""
                UPDATE "納品先マスタ" SET "納品リードタイム日数" = NULL WHERE "取引先コード" = ?""", 目印);
        assertThat(画面(指示の画面)).contains("value=\"2039-12-28\"", "未定");
    }

    @Tag("US-29-AC2")
    @Test
    void 指示すると_出荷ができて出荷指示済になり_在庫は減らない() throws Exception {
        指示する("2039-12-26").andExpect(redirectedUrl(一覧)).andExpect(flash().attribute("message",
                matchesPattern(受注 + " の 1 行目の出荷を指示しました。出荷番号は SH-\\d{6}-\\d{4}、出荷日は 2039-12-26 です。")));

        assertThat(出荷()).containsExactly(目印 + " 1 2039-12-26 出荷指示 1 " + 目印 + " LT-" + 目印 + " 100 admin");
        assertThat(受注明細()).isEqualTo("出荷指示済 2 admin");
        assertThat(在庫()).isEqualTo("100 100");
        assertThat(監査ログ()).containsExactly("admin 確定 成功 " + 受注 + " の 1 行目 100 個");
        assertThat(画面(一覧)).doesNotContain(受注);
        assertThat(画面("/order-balance")).doesNotContain(目印);
    }

    @Tag("US-29-AC5")
    @Test
    void 納期に間に合わない日は_警告を出し_承知すると指示できる() throws Exception {
        指示する("2039-12-27").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("2039-12-29 になり、納期 2039-12-28 を過ぎます")))
                .andExpect(content().string(containsString("name=\"late\"")));
        何も残っていない();

        mvc.perform(post(指示の画面).with(csrf()).param("request", UUID.randomUUID().toString())
                .param("shipDate", "2039-12-27").param("late", "accepted")).andExpect(redirectedUrl(一覧));
        assertThat(出荷()).hasSize(1);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            ''         | 出荷日を入力してください
            2039-02-30 | 出荷日を入力してください
            2026-12-01 | 出荷日には、今日以降の日付を入力してください
            """)
    void 誤った日は断る(String 出荷日, String 理由) throws Exception {
        指示する(出荷日).andExpect(status().isUnprocessableContent()).andExpect(content().string(containsString(理由)));
        何も残っていない();
    }

    @Test
    void 同じ要求の送り直しは一度目の結果を返し_違う内容や別の要求は断る() throws Exception {
        String 要求 = UUID.randomUUID().toString();
        指示する("2039-12-26", 要求);

        指示する("2039-12-26", 要求).andExpect(redirectedUrl(一覧));
        指示する("2039-12-25", 要求).andExpect(status().isConflict())
                .andExpect(content().string(containsString("すでに別の内容で受け付けています")));
        指示する("2039-12-26").andExpect(status().isConflict())
                .andExpect(content().string(containsString("この受注明細は、すでに出荷を指示しています")));
        assertThat(出荷()).hasSize(1);
        assertThat(監査ログ()).hasSize(1);
    }

    @Tag("US-29-AC4")
    @Test
    void 引当済でない明細や_ない明細は指示できない() throws Exception {
        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "ステータス" = '計画済' WHERE "受注番号" = ?""", 受注);

        指示する("2039-12-26").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("引当済でない受注明細は、出荷を指示できません")));
        assertThat(出荷()).isEmpty();
        mvc.perform(post(一覧 + "/SO-NONE/1").with(csrf()).param("request", UUID.randomUUID().toString())
                .param("shipDate", "2039-12-26")).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("受注明細を選び直してください")));
    }

    @Test
    void 二人が同時に指示しても_出荷は一つだけできる() throws SQLException {
        try (ExecutorService 並行 = Executors.newFixedThreadPool(2);
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 文 = 先客.prepareStatement("""
                        SELECT 1 FROM "受注明細データ" WHERE "受注番号" = ? FOR UPDATE""")) {
            先客.setAutoCommit(false);
            文.setString(1, 受注);
            文.execute();
            Executor ログインしたまま = new DelegatingSecurityContextExecutor(並行, TestSecurityContextHolder.getContext());
            List<CompletableFuture<String>> 作業 = Stream.of(1, 2).map(人 -> CompletableFuture
                    .supplyAsync(this::指示の結果, ログインしたまま)).toList();
            await().untilAsserted(() -> assertThat(jdbcTemplate.queryForObject("""
                    SELECT count(*) FROM pg_stat_activity
                    WHERE wait_event_type = 'Lock' AND datname = current_database()""", Integer.class)).isEqualTo(2));
            先客.rollback();
            assertThat(作業.stream().map(CompletableFuture::join).toList())
                    .containsExactlyInAnyOrder("指示した", "この受注明細は、すでに出荷を指示しています");
        }
        assertThat(出荷()).hasSize(1);
    }

    @Test
    void 出荷の指示と引当の取消を同時に行っても_片方だけが通る() throws SQLException {
        try (ExecutorService 並行 = Executors.newFixedThreadPool(2);
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 文 = 先客.prepareStatement("""
                        SELECT 1 FROM "受注明細データ" WHERE "受注番号" = ? FOR UPDATE""")) {
            先客.setAutoCommit(false);
            文.setString(1, 受注);
            文.execute();
            Executor ログインしたまま = new DelegatingSecurityContextExecutor(並行, TestSecurityContextHolder.getContext());
            CompletableFuture<String> 指示する人 = CompletableFuture.supplyAsync(this::指示の結果, ログインしたまま);
            CompletableFuture<String> 取り消す人 = CompletableFuture.supplyAsync(this::引当の取消の結果, ログインしたまま);
            await().untilAsserted(() -> assertThat(jdbcTemplate.queryForObject("""
                    SELECT count(*) FROM pg_stat_activity
                    WHERE wait_event_type = 'Lock' AND datname = current_database()""", Integer.class)).isEqualTo(2));
            先客.rollback();
            assertThat(List.of(指示する人.join(), 取り消す人.join())).containsAnyOf("指示した", "取り消した")
                    .doesNotContainSequence("指示した", "取り消した");
        }
        int 引当残 = jdbcTemplate.queryForList("""
                SELECT SUM("引当増減数")::int FROM "在庫受払データ" u JOIN "在庫情報" z ON z."ID" = u."在庫ID"
                WHERE z."品目コード" = ?""", Integer.class, 目印).getFirst();
        assertThat(引当残).isEqualTo(出荷().size() * 100);
    }

    private String 引当の取消の結果() {
        try {
            引当.取り消す(new 製品コード(目印), new 受注明細番号(new 受注番号(受注), 1));
            return "取り消した";
        } catch (業務ルール違反 断り) {
            return 断り.getMessage();
        }
    }

    @Test
    void 受注明細を押さえるのを待った後は_その間に記録した出荷済の数を読む() throws Exception {
        指示する("2039-12-26");
        try (ExecutorService 並行 = Executors.newSingleThreadExecutor();
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 押さえる = 先客.prepareStatement("""
                        SELECT 1 FROM "受注明細データ" WHERE "受注番号" = ? FOR UPDATE""");
                PreparedStatement 出荷する = 先客.prepareStatement("""
                        UPDATE "出荷明細データ" SET "実績数量" = "指示数量" WHERE "受注明細ID" IN
                            (SELECT "ID" FROM "受注明細データ" WHERE "受注番号" = ?)""")) {
            先客.setAutoCommit(false);
            押さえる.setString(1, 受注);
            押さえる.execute();
            CompletableFuture<Integer> 出荷済数 = CompletableFuture.supplyAsync(
                    () -> 取引.execute(状況 -> 受注の保管庫.押さえて読む(new 受注明細番号(new 受注番号(受注), 1))
                            .orElseThrow().出荷済数()), 並行);
            await().untilAsserted(() -> assertThat(jdbcTemplate.queryForObject("""
                    SELECT count(*) FROM pg_stat_activity
                    WHERE wait_event_type = 'Lock' AND datname = current_database()""", Integer.class)).isEqualTo(1));
            出荷する.setString(1, 受注);
            assertThat(出荷する.executeUpdate()).isEqualTo(1);
            先客.commit();
            assertThat(出荷済数.join()).isEqualTo(100);
        }
    }

    @Test
    void ほかの受注明細で使った要求では_何も残らない() throws Exception {
        String ほかの目印 = UUID.randomUUID().toString().substring(0, 8);
        String 要求 = UUID.randomUUID().toString();
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, ほかの目印);
        mvc.perform(post(一覧 + "/SO-" + ほかの目印 + "/1").with(csrf()).param("request", 要求)
                .param("shipDate", "2039-12-26")).andExpect(redirectedUrl(一覧));

        指示する("2039-12-26", 要求).andExpect(status().isConflict());
        何も残っていない();
    }

    @Tag("US-29-AC3")
    @Tag("US-30-AC1")
    @Tag("US-30-AC2")
    @Tag("US-30-AC3")
    @Test
    void 同じ納品先の明細は_一つの出荷にまとめ_納品書は一枚で出し直せる() throws Exception {
        二行目を引き当てる();
        assertThat(画面(指示の画面)).contains("name=\"others\"", 受注 + "/2");

        まとめて指示する().andExpect(redirectedUrl(一覧));
        String 番号 = 出荷番号();

        assertThat(出荷()).hasSize(2);
        assertThat(受注明細の状態()).containsExactly("出荷指示済", "出荷指示済");
        assertThat(画面(一覧)).contains(番号, "/shipments/" + 番号 + "/delivery-note");
        for (int 回 = 0; 回 < 2; 回++) {
            assertThat(画面("/shipments/" + 番号 + "/delivery-note"))
                    .contains("納品書", 番号, "卸売企業の倉庫", "製品 " + 目印, 受注 + " の 1 行目", 受注 + " の 2 行目",
                            "2039-12-28", "id=\"print\"");
        }
    }

    @Test
    void まとめた出荷は_納品すると全部の明細が納品済になる() throws Exception {
        二行目を引き当てる();
        まとめて指示する();
        String 番号 = 出荷番号();
        jdbcTemplate.update("""
                UPDATE "出荷データ" SET "出荷予定日" = CURRENT_DATE WHERE "出荷番号" = ?""", 番号);
        String 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo")).toString();

        assertThat(画面("/deliveries/" + 番号)).contains(受注 + " の 1 行目", 受注 + " の 2 行目");
        mvc.perform(post("/deliveries/" + 番号).with(csrf()).param("request", UUID.randomUUID().toString())
                .param("shippedOn", 今日).param("deliveredOn", 今日)).andExpect(status().is3xxRedirection());

        assertThat(受注明細の状態()).containsExactly("納品済", "納品済");
        assertThat(在庫()).isEqualTo("0 0");
        取り消す(番号).andExpect(flash().attribute("error", "納品した出荷は、取り消せません"));
    }

    @Tag("US-29-AC7")
    @Test
    void 取り消すと_明細は引当済に戻り_納品書は出せず_もう一度指示できる() throws Exception {
        指示する("2039-12-26");
        String 番号 = 出荷番号();

        取り消す(番号).andExpect(redirectedUrl(一覧))
                .andExpect(flash().attribute("message", 番号 + " の出荷指示を取り消しました。"));

        assertThat(受注明細の状態()).containsExactly("引当済");
        assertThat(在庫()).isEqualTo("100 100");
        assertThat(監査ログ()).containsExactly("admin 確定 成功 " + 受注 + " の 1 行目 100 個",
                "admin 取消 成功 " + 受注 + " の 1 行目の出荷指示を取り消し");
        mvc.perform(get("/shipments/" + 番号 + "/delivery-note")).andExpect(status().isNotFound());
        取り消す(番号).andExpect(flash().attribute("error", "この出荷は、すでに取り消しています"));
        指示する("2039-12-26").andExpect(redirectedUrl(一覧));
    }

    @Tag("US-29-AC1")
    @Tag("US-29-AC6")
    @Test
    void 一覧は納期と顧客で絞り込め_納期が近い未引当の明細を知らせる() throws Exception {
        assertThat(画面(一覧 + "?from=2039-12-28&to=2039-12-28&customer=" + 目印)).contains(受注);
        assertThat(画面(一覧 + "?from=2039-12-29")).doesNotContain(受注);
        assertThat(画面(一覧 + "?customer=NOBODY")).doesNotContain(受注);

        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "ステータス" = '受注済', "納期" = CURRENT_DATE + 3 WHERE "受注番号" = ?""", 受注);

        assertThat(画面(一覧)).contains("納期が近い未引当の受注明細", 受注);
    }

    private void 二行目を引き当てる() {
        二行目の受注と在庫を足す();
        二行目の引当を足す();
    }

    private void 二行目の受注と在庫を足す() {
        String 二行目 = "LT2-" + 目印;
        jdbcTemplate.update("""
                INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期",
                    "納品先番号", "ステータス", "作成者", "更新者")
                SELECT "受注番号", 2, "取引先コード", "品目コード", 100, "納期", "納品先番号", '引当済', 'test', 'test'
                FROM "受注明細データ" WHERE "受注番号" = ? AND "受注行番号" = 1""", 受注);
        jdbcTemplate.update("""
                INSERT INTO "作業指示データ" ("作業指示番号", "作業指示日", "品目コード", "作業指示数", "場所コード", "ステータス",
                    "作成者", "更新者")
                SELECT ?, "作業指示日", "品目コード", 100, "場所コード", "ステータス", 'test', 'test'
                FROM "作業指示データ" WHERE "作業指示番号" = ?""", 二行目, "LT-" + 目印);
        jdbcTemplate.update("""
                INSERT INTO "工程検査データ" ("工程検査番号", "作業指示番号", "検査回", "工程コード", "品目コード", "検査日",
                    "検査担当者コード", "検査数量", "合格数", "不合格数", "判定", "確定要求ID", "作成者", "更新者")
                VALUES (?, ?, 1, 'FINISH', ?, '2039-02-09', ?, 100, 100, 0, '合格', gen_random_uuid(), 'test', 'test')""",
                "IN2-" + 目印, 二行目, 目印, "WK-" + 目印);
        jdbcTemplate.update("""
                INSERT INTO "在庫情報" ("場所コード", "品目コード", "作業指示番号", "在庫開始日", "作成者", "更新者")
                VALUES ('WH-PRODUCT', ?, ?, '2039-02-09', 'test', 'test')""", 目印, 二行目);
    }

    private void 二行目の引当を足す() {
        String 二行目 = "LT2-" + 目印;
        jdbcTemplate.update("""
                INSERT INTO "受注引当データ" ("受注明細ID", "在庫ID", "引当数量", "引当契機", "引当要求ID", "作成者", "更新者")
                SELECT m."ID", z."ID", 100, '検査時自動', gen_random_uuid(), 'test', 'test'
                FROM "受注明細データ" m JOIN "在庫情報" z ON z."作業指示番号" = ?
                WHERE m."受注番号" = ? AND m."受注行番号" = 2""", 二行目, 受注);
        jdbcTemplate.update("""
                INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時",
                    "工程検査番号", "作成者", "更新者")
                SELECT "ID", 1, '検査入庫', 100, 0, now(), ?, 'test', 'test' FROM "在庫情報" WHERE "作業指示番号" = ?""",
                "IN2-" + 目印, 二行目);
        jdbcTemplate.update("""
                INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時",
                    "受注引当ID", "作成者", "更新者")
                SELECT z."ID", 2, '引当', 0, 100, now(), h."ID", 'test', 'test'
                FROM "在庫情報" z JOIN "受注引当データ" h ON h."在庫ID" = z."ID" WHERE z."作業指示番号" = ?""", 二行目);
    }

    private ResultActions まとめて指示する() throws Exception {
        return mvc.perform(post(指示の画面).with(csrf()).param("request", UUID.randomUUID().toString())
                .param("shipDate", "2039-12-26").param("others", 受注 + "/2"));
    }

    private ResultActions 取り消す(String 番号) throws Exception {
        return mvc.perform(post("/shipments/" + 番号 + "/cancel").with(csrf()));
    }

    private String 出荷番号() {
        return jdbcTemplate.queryForObject("""
                SELECT "出荷番号" FROM "出荷データ" WHERE "取引先コード" = ?""", String.class, 目印);
    }

    private List<String> 受注明細の状態() {
        return jdbcTemplate.queryForList(
                "SELECT CAST(\"ステータス\" AS VARCHAR) FROM \"受注明細データ\" WHERE \"受注番号\" = ? ORDER BY \"受注行番号\"",
                String.class, 受注);
    }

    @Tag("US-14-AC4")
    @Tag("US-32-AC1")
    @Tag("US-32-AC2")
    @Tag("US-32-AC3")
    @Test
    @WithAnonymousUser
    void 未ログインでは開けない() throws Exception {
        mvc.perform(get(一覧)).andExpect(redirectedUrl("/login"));
        mvc.perform(get(指示の画面)).andExpect(redirectedUrl("/login"));
        指示する("2039-12-26").andExpect(redirectedUrl("/login"));
    }

    private String 指示の結果() {
        try {
            指示.指示する(List.of(番号()), new 指示の内容(LocalDate.of(2039, 12, 26), false, new 確定要求ID(UUID.randomUUID())));
            return "指示した";
        } catch (登録済み 違反) {
            return 違反.getMessage();
        }
    }

    private 受注明細番号 番号() {
        return new 受注明細番号(new 受注番号(受注), 1);
    }

    private void 何も残っていない() {
        assertThat(出荷()).isEmpty();
        assertThat(監査ログ()).isEmpty();
        assertThat(受注明細()).isEqualTo("引当済 1 test");
    }

    private ResultActions 指示する(String 出荷日) throws Exception {
        return 指示する(出荷日, UUID.randomUUID().toString());
    }

    private ResultActions 指示する(String 出荷日, String 要求) throws Exception {
        return mvc.perform(post(指示の画面).with(csrf()).param("request", 要求).param("shipDate", 出荷日));
    }

    private String 画面(String パス) throws Exception {
        return mvc.perform(get(パス)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private String 受注明細() {
        return jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', "ステータス", "バージョン", "更新者") FROM "受注明細データ" WHERE "受注番号" = ?""",
                String.class, 受注);
    }

    private String 在庫() {
        return jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', SUM("在庫数量")::int, SUM("引当済数")::int) FROM "在庫残高" WHERE "品目コード" = ?""",
                String.class, 目印);
    }

    private List<String> 出荷() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', s."取引先コード", s."納品先番号", s."出荷予定日", s."ステータス", m."出荷行番号",
                                 m."品目コード", z."作業指示番号", m."指示数量"::int, m."作成者")
                FROM "出荷データ" s JOIN "出荷明細データ" m ON m."出荷番号" = s."出荷番号"
                JOIN "受注引当データ" h ON h."ID" = m."受注引当ID" JOIN "在庫情報" z ON z."ID" = h."在庫ID"
                WHERE s."取引先コード" = ?""", String.class, 目印);
    }

    private List<String> 監査ログ() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "ログインID", "操作", "結果", "備考") FROM "監査ログデータ"
                WHERE "テーブル名" = '出荷データ' AND "レコードID" LIKE 'SH-%' AND "備考" LIKE ?""",
                String.class, 受注 + " %");
    }
}
