package com.example.productionmanagement.planning.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.出荷待ちの用意;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.application.在庫の引当;
import com.example.productionmanagement.planning.domain.引当の選択;
import com.example.productionmanagement.planning.domain.選んだ受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.確定要求ID;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutor;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** 受注明細と在庫を突き合わせ、在庫を引き当て、取り消す（US-11、US-12、S-05）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "planner", roles = "生産管理課")
class 在庫の引当Test {

    /** DB は共有なので、テストごとに別の製品、受注、在庫を使う。目印を製品コードにも使う。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 12);
    private final String 受注 = "SO-" + 目印;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 在庫の引当 引当;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    /** 1 行目は 100 個を引当済。2 行目は納期が早く、3 行目は遅い。 */
    @BeforeEach
    void 百個を引当済の受注明細と_在庫を待つ二行を用意する() {
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, 目印);
        明細を足す(2, 60, "2039-01-10");
        明細を足す(3, 70, "2039-03-10");
    }

    @Tag("US-12-AC2")
    @Tag("US-12-AC3")
    @Test
    void 製品を開くと_受注明細が納期の順に並び_引当の状況が分かる() throws Exception {
        String 本文 = 画面();

        assertThat(行(本文, 2)).contains("<td>2039-01-10</td>", "<td>60</td>", "<td>0</td>", "<td>受注済</td>", "在庫不足")
                .doesNotContain("取り消す");
        assertThat(行(本文, 1)).contains("<td>100</td>", "<td>引当済</td>", "取り消す").doesNotContain("checkbox");
        assertThat(本文.indexOf(明細(2))).isLessThan(本文.indexOf(明細(3)));
        assertThat(本文).contains("<dd>130 個</dd>");
        mvc.perform(get("/order-balance/PROD-NONE")).andExpect(status().isNotFound());
    }

    @Tag("US-12-AC1")
    @Tag("US-12-AC4")
    @Test
    void 引当を取り消すと_在庫が戻り_納期の早い明細から候補になる() throws Exception {
        取り消す(1).andExpect(redirectedUrl(場所()));

        assertThat(状態(1)).isEqualTo("受注済 0");
        assertThat(在庫()).isEqualTo("100 0");
        assertThat(jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', u."受払区分", u."引当増減数"::int, u."作成者") FROM "在庫受払データ" u
                JOIN "在庫情報" z ON z."ID" = u."在庫ID" WHERE z."品目コード" = ? ORDER BY u."受払連番" DESC LIMIT 1""",
                String.class, 目印)).isEqualTo("引当解除 -100 planner");
        String 本文 = 画面();
        assertThat(行(本文, 2)).contains("LT-" + 目印 + " から 60 個", "checked");
        取り消す(1).andExpect(status().isConflict())
                .andExpect(content().string(containsString("すでに取り消しています")));
    }

    @Test
    void 引き当てると_全量そろった明細は引当済になり_足りない明細は不足に残る() throws Exception {
        取り消す(1);

        引き当てる(UUID.randomUUID(), 明細(3), 明細(2)).andExpect(redirectedUrl(場所()));

        assertThat(状態(2)).isEqualTo("引当済 60");
        assertThat(状態(3)).isEqualTo("受注済 40");
        assertThat(在庫()).isEqualTo("100 100");
        assertThat(画面()).contains("<dt>受注残</dt><dd>130 個</dd>", "<dt>不足数</dt><dd>130 個</dd>");
        assertThat(jdbcTemplate.queryForList("""
                SELECT DISTINCT h."引当契機"::text FROM "受注引当データ" h JOIN "受注明細データ" m ON m."ID" = h."受注明細ID"
                WHERE m."受注番号" = ? AND m."受注行番号" > 1""", String.class, 受注)).containsExactly("手動");
    }

    @Tag("US-12-AC2")
    @Test
    void 一部だけ引き当てた明細からロットを作ると_残りの数だけを作る() throws Exception {
        取り消す(1);
        引き当てる(UUID.randomUUID(), 明細(2), 明細(3));

        mvc.perform(post("/production-lots").with(csrf()).param("order", 受注).param("line", "3"))
                .andExpect(redirectedUrl("/order-balance"));

        assertThat(jdbcTemplate.queryForObject("""
                SELECT "作業指示数"::int FROM "作業指示データ" WHERE "品目コード" = ? AND "ステータス" = '計画'""",
                Integer.class, 目印)).isEqualTo(30);
        assertThat(状態(3)).isEqualTo("計画済 40");
        引き当てる(UUID.randomUUID(), 明細(3)).andExpect(status().isUnprocessableContent());

        取り消す(3).andExpect(redirectedUrl(場所()));
        assertThat(状態(3)).isEqualTo("受注済 0");
        assertThat(行(画面(), 3)).contains("<td>70</td>", "<td>0</td>", "<td>30</td>", "<td>40</td>", " から 40 個");
        引き当てる(UUID.randomUUID(), 明細(3)).andExpect(redirectedUrl(場所()));
        assertThat(状態(3)).isEqualTo("計画済 40");
    }

    @Test
    void 在庫が足りない選択は断り_選んだ明細を残す() throws Exception {
        引き当てる(UUID.randomUUID(), 明細(2)).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("未引当の在庫は 0 個です")))
                .andExpect(content().string(containsString("checked")));
        引き当てる(UUID.randomUUID()).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("引き当てる受注明細を選んでください")));
        引き当てる(UUID.randomUUID(), "SO-1/x").andExpect(status().isUnprocessableContent());
        引き当てる(UUID.randomUUID(), "SO-NONE/1").andExpect(status().isUnprocessableContent());
        引き当てる(UUID.randomUUID(), 明細(1)).andExpect(status().isConflict());
        assertThat(状態(2)).isEqualTo("受注済 0");
    }

    @Test
    void 同じ要求を送り直しても_一度だけ引き当て_違う内容は断る() throws Exception {
        取り消す(1);
        UUID 要求 = UUID.randomUUID();
        引き当てる(要求, 明細(3)).andExpect(redirectedUrl(場所()));

        引き当てる(要求, 明細(3)).andExpect(redirectedUrl(場所()));
        引き当てる(要求, 明細(2), 明細(3)).andExpect(status().isConflict());

        assertThat(在庫()).isEqualTo("100 70");
        assertThat(状態(2)).isEqualTo("受注済 0");
    }

    @Test
    void 出荷を指示した明細の引当は取り消せない() throws Exception {
        出荷待ちの用意.出荷を指示する(jdbcTemplate, 目印);

        assertThat(行(画面(), 1)).doesNotContain("取り消す");
        取り消す(1).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("出荷を指示した受注明細の引当は、取り消せません")));
        assertThat(在庫()).isEqualTo("100 100");
    }

    /** 受注明細は別の行なので、在庫の行を先に押さえておき、2 人が待つ形にそろえてから放す。 */
    @Tag("US-11-AC3")
    @Test
    void 二人が同時に引き当てても_在庫の数を超えない() throws SQLException {
        引当.取り消す(new 製品コード(目印), 番号(1));
        try (ExecutorService 二人 = Executors.newFixedThreadPool(2);
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 文 = 先客.prepareStatement("""
                        SELECT 1 FROM "在庫情報" WHERE "品目コード" = ? FOR UPDATE""")) {
            先客.setAutoCommit(false);
            文.setString(1, 目印);
            文.execute();
            Executor ログインしたまま = new DelegatingSecurityContextExecutor(二人);
            List<CompletableFuture<Void>> 作業 = Stream.of(2, 3)
                    .map(行 -> CompletableFuture.runAsync(() -> 一人が引き当てる(行), ログインしたまま)).toList();
            await().untilAsserted(() -> assertThat(待っている処理の数()).isEqualTo(2));
            先客.rollback();
            作業.forEach(CompletableFuture::join);
        }

        assertThat(在庫()).isEqualTo("100 100");
    }

    @Test
    void 不足がある製品だけに絞り込める() throws Exception {
        mvc.perform(get("/order-balance").param("shortage", "true"))
                .andExpect(content().string(containsString("href=\"" + 場所() + "\"")));
        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "ステータス" = '取消', "取消日時" = now()
                WHERE "受注番号" = ? AND "受注行番号" > 1""", 受注);
        取り消す(1);

        mvc.perform(get("/order-balance")).andExpect(content().string(containsString("href=\"" + 場所() + "\"")));
        mvc.perform(get("/order-balance").param("shortage", "true"))
                .andExpect(content().string(not(containsString("href=\"" + 場所() + "\""))));
        mvc.perform(get("/stocks")).andExpect(content().string(containsString("href=\"" + 場所() + "\"")));
    }

    private void 一人が引き当てる(int 行) {
        引当.引き当てる(new 引当の選択(new 製品コード(目印), new 選んだ受注明細(List.of(番号(行))),
                new 確定要求ID(UUID.randomUUID())));
    }

    private 受注明細番号 番号(int 行) {
        return new 受注明細番号(new 受注番号(受注), 行);
    }

    private Integer 待っている処理の数() {
        return jdbcTemplate.queryForObject("""
                SELECT count(*) FROM pg_stat_activity
                WHERE wait_event_type = 'Lock' AND datname = current_database()""", Integer.class);
    }
    private void 明細を足す(int 行, int 数, String 納期) {
        jdbcTemplate.update("""
                INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期",
                                              "納品先番号", "作成者", "更新者")
                VALUES (?, ?, ?, ?, ?, CAST(? AS DATE), 1, 'test', 'test')""", 受注, 行, 目印, 目印, 数, 納期);
    }

    private String 場所() {
        return "/order-balance/" + 目印;
    }

    private String 明細(int 行) {
        return 受注 + "/" + 行;
    }

    private ResultActions 引き当てる(UUID 要求, String... 明細) throws Exception {
        MockHttpServletRequestBuilder 送信 = post(場所() + "/allocations").with(csrf()).param("request", 要求.toString());
        return mvc.perform(明細.length == 0 ? 送信 : 送信.param("lines", 明細));
    }

    private ResultActions 取り消す(int 行) throws Exception {
        return mvc.perform(post(場所() + "/releases").with(csrf()).param("line", 明細(行)));
    }

    private String 画面() throws Exception {
        return mvc.perform(get(場所())).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private String 行(String 本文, int 行) {
        return List.of(本文.split("<tr>")).stream()
                .filter(一行 -> 一行.contains("<td>" + 受注 + "</td>") && 一行.contains("<td>" + 行 + "</td>"))
                .findFirst().orElseThrow();
    }

    private String 状態(int 行) {
        return jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', m."ステータス", (
                    SELECT COALESCE(SUM(u."引当増減数"), 0)::int FROM "受注引当データ" h
                    JOIN "在庫受払データ" u ON u."受注引当ID" = h."ID" WHERE h."受注明細ID" = m."ID"))
                FROM "受注明細データ" m WHERE m."受注番号" = ? AND m."受注行番号" = ?""", String.class, 受注, 行);
    }

    private String 在庫() {
        return jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', "在庫数量"::int, "引当済数"::int) FROM "在庫残高" WHERE "品目コード" = ?""",
                String.class, 目印);
    }
}
