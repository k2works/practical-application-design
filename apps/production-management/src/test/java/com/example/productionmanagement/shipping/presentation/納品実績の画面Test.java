package com.example.productionmanagement.shipping.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.出荷待ちの用意;
import com.example.productionmanagement.database.確定したロットの用意;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.quality.application.検査の登録;
import com.example.productionmanagement.quality.domain.検査の内容;
import com.example.productionmanagement.quality.domain.検査数;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.shipping.application.納品の登録;
import com.example.productionmanagement.shipping.domain.出荷番号;
import com.example.productionmanagement.shipping.domain.納品実績;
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
import java.util.function.Supplier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

/** 出荷を指示した製品の、納品実績を登録する（S-13、US-31）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "生産管理課")
class 納品実績の画面Test {

    private static final String 一覧 = "/deliveries";
    private static final LocalDate 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo"));

    /** DB は共有なので、テストごとに別の製品、受注、ロットを使う。納期は 2039-12-28。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private final String 受注 = "SO-" + 目印;
    private final String ロット = "LT-" + 目印;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 納品の登録 登録;

    @Autowired
    private 検査の登録 検査の登録;

    private String 番号;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 出荷を指示した受注明細を用意する() {
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, 目印);
        番号 = 出荷待ちの用意.出荷を指示する(jdbcTemplate, 目印);
    }

    @Test
    void 一覧には_納品を待つ出荷が出て_登録の画面には今日が入っている() throws Exception {
        assertThat(画面(一覧)).contains(番号, 受注, "製品 " + 目印, "卸売企業の倉庫", "2039-12-28");
        assertThat(画面(一覧 + "/" + 番号)).contains("name=\"shippedOn\" value=\"" + 今日 + "\"",
                "name=\"deliveredOn\" value=\"" + 今日 + "\"");
        mvc.perform(get(一覧 + "/SH-NONE")).andExpect(status().isNotFound());
    }

    @Tag("US-31-AC1")
    @Tag("US-31-AC2")
    @Test
    void 登録すると_在庫と引当済が同じ数だけ減り_受注明細が納品済になる() throws Exception {
        登録する(今日.minusDays(1), 今日).andExpect(redirectedUrl(一覧 + "/" + 番号)).andExpect(flash().attribute("message",
                番号 + " の納品実績を登録しました。製品在庫から 100 個を出荷しました。"));

        assertThat(出荷()).isEqualTo(今日.minusDays(1) + " " + 今日 + " 納品済 2 admin 100 admin");
        assertThat(払出()).containsExactly("3 -100 -100 1 admin");
        assertThat(在庫()).containsExactly("0 0");
        assertThat(受注明細()).isEqualTo("納品済 2 admin");
        assertThat(監査ログ()).containsExactly("admin 確定 成功 " + 受注 + " の 1 行目 100 個 納品");
        assertThat(画面(一覧)).doesNotContain(番号);
        assertThat(画面("/order-balance")).doesNotContain(目印);
        assertThat(画面(一覧 + "/" + 番号)).contains("登録した納品実績").doesNotContain("納期遅延", "<form class");
    }

    @Tag("US-31-AC4")
    @Test
    void 納期を過ぎた納品は_納期遅延と示す() throws Exception {
        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "納期" = CAST(? AS DATE) WHERE "受注番号" = ?""", 今日.minusDays(1).toString(), 受注);

        登録する(今日, 今日).andExpect(status().is3xxRedirection());
        assertThat(画面(一覧 + "/" + 番号)).contains("納期遅延");
    }

    @Test
    void 誤った日は断り_何も残さない() throws Exception {
        登録する(今日, 今日.plusDays(1)).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("今日までの日付を入力してください")));
        登録する(今日, 今日.minusDays(1)).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("出荷日以後の日付を入力してください")));
        送る("", 今日.toString(), UUID.randomUUID().toString()).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("出荷日を入力してください")));
        送る(今日.toString(), "", UUID.randomUUID().toString()).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("納品日を入力してください")));
        何も残っていない();
    }

    @Test
    void 同じ要求の送り直しは一度目の結果を返し_違う内容や別の要求は断る() throws Exception {
        String 要求 = UUID.randomUUID().toString();
        送る(今日.toString(), 今日.toString(), 要求);

        送る(今日.toString(), 今日.toString(), 要求).andExpect(redirectedUrl(一覧 + "/" + 番号));
        送る(今日.minusDays(1).toString(), 今日.toString(), 要求).andExpect(status().isConflict())
                .andExpect(content().string(containsString("すでに別の内容で受け付けています")));
        登録する(今日, 今日).andExpect(status().isConflict())
                .andExpect(content().string(containsString("この出荷は、すでに納品実績を登録しています")))
                .andExpect(content().string(containsString("登録した納品実績")));
        assertThat(払出()).hasSize(1);
        assertThat(監査ログ()).hasSize(1);
    }

    @Test
    void ほかの出荷で使った要求では_何も残らない() throws Exception {
        String ほかの目印 = UUID.randomUUID().toString().substring(0, 8);
        String 要求 = UUID.randomUUID().toString();
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, ほかの目印);
        登録.登録する(new 出荷番号(出荷待ちの用意.出荷を指示する(jdbcTemplate, ほかの目印)),
                new 納品実績(今日, 今日, 確定要求ID.読む(要求)));

        送る(今日.toString(), 今日.toString(), 要求).andExpect(status().isConflict());
        何も残っていない();
    }

    @Test
    void 在庫が足りなければ_何も残さない() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時",
                                              "受注引当ID", "作成者", "更新者")
                SELECT "在庫ID", 3, '引当解除', 0, -1, now(), "ID", 'test', 'test' FROM "受注引当データ"
                WHERE "在庫ID" = (SELECT "ID" FROM "在庫情報" WHERE "品目コード" = ?)""", 目印);

        登録する(今日, 今日).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("出荷できる数は、1〜99 個です")));
        何も残っていない();
    }

    @Test
    void 二人が同時に登録しても_払出は一度だけになる() throws SQLException {
        Supplier<String> 納品 = this::登録の結果;

        assertThat(同時に行う(List.of(納品, 納品)))
                .containsExactlyInAnyOrder("登録した", "この出荷は、すでに納品実績を登録しています");
        assertThat(払出()).hasSize(1);
    }

    @Test
    void 同じ受注に応える別のロットの検査と重なっても_納品済の受注には引き当てない() throws SQLException {
        String 別のロット = ロット + "-B";
        確定したロットの用意.ロットを足す(jdbcTemplate, 目印, 別のロット, "仕掛", LocalDate.of(2039, 2, 14));
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, 別のロット);

        assertThat(同時に行う(List.of(this::登録の結果, () -> 検査の登録.登録する(new ロット番号(別のロット),
                new 検査の内容(new 検査数(100, 0), new 担当者コード("WK-" + 目印), new 確定要求ID(UUID.randomUUID())))
                .ロット().値()))).containsExactly("登録した", 別のロット);

        assertThat(在庫()).containsExactlyInAnyOrder("0 0", "100 0");
        assertThat(受注明細()).isEqualTo("納品済 2 admin");
    }

    @Tag("US-31-AC3")
    @Test
    void 一部だけ納品すると_残りは引当済のまま_次の出荷指示に回る() throws Exception {
        一部を納品する("60").andExpect(flash().attribute("message",
                番号 + " の納品実績を登録しました。製品在庫から 60 個を出荷しました。"));

        assertThat(在庫()).containsExactly("40 40");
        assertThat(受注明細()).isEqualTo("引当済 2 admin");
        assertThat(画面("/shipping-instructions")).contains(受注, "<td>40</td>");
        assertThat(画面("/shipping-instructions/" + 受注 + "/1")).contains("40 個");
        assertThat(画面(一覧 + "/" + 番号)).contains("納品した数", "60 個");
    }

    @Test
    void 指示した数を超える数や_零は_納品できない() throws Exception {
        一部を納品する("101").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("納品した数は、指示した数までにしてください")));
        一部を納品する("0").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("納品した数を入力してください")));
        何も残っていない();
    }

    @Tag("US-31-AC4")
    @Test
    void 納期に遅れた納品には_遅れた理由を登録できる() throws Exception {
        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "納期" = CAST(? AS DATE) WHERE "受注番号" = ?""", 今日.minusDays(1).toString(), 受注);
        登録する(今日, 今日);
        assertThat(画面(一覧 + "/" + 番号)).contains("納期遅延", "遅れた理由を入力してください", "name=\"reason\"");

        mvc.perform(post(一覧 + "/" + 番号 + "/delay-reason").with(csrf()).param("reason", "トラックの手配が遅れた"))
                .andExpect(redirectedUrl(一覧 + "/" + 番号));

        assertThat(画面(一覧 + "/" + 番号)).contains("トラックの手配が遅れた").doesNotContain("遅れた理由を入力してください");
        assertThat(監査ログ()).hasSize(2);
    }

    private ResultActions 一部を納品する(String 数) throws Exception {
        return mvc.perform(post(一覧 + "/" + 番号).with(csrf()).param("request", UUID.randomUUID().toString())
                .param("shippedOn", 今日.toString()).param("deliveredOn", 今日.toString())
                .param("lines", 受注 + "/1").param("quantities", 数));
    }

    @Tag("US-14-AC4")
    @Tag("US-32-AC1")
    @Tag("US-32-AC2")
    @Tag("US-32-AC3")
    @Test
    @WithAnonymousUser
    void 未ログインでは開けない() throws Exception {
        mvc.perform(get(一覧)).andExpect(redirectedUrl("/login"));
        mvc.perform(get(一覧 + "/" + 番号)).andExpect(redirectedUrl("/login"));
        登録する(今日, 今日).andExpect(redirectedUrl("/login"));
    }

    /** 受注明細を先に押さえておき、全員が待ったところで放す。 */
    private List<String> 同時に行う(List<Supplier<String>> 操作) throws SQLException {
        try (ExecutorService 並行 = Executors.newFixedThreadPool(2);
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 文 = 先客.prepareStatement("""
                        SELECT 1 FROM "受注明細データ" WHERE "受注番号" = ? FOR UPDATE""")) {
            先客.setAutoCommit(false);
            文.setString(1, 受注);
            文.execute();
            Executor ログインしたまま = new DelegatingSecurityContextExecutor(並行, TestSecurityContextHolder.getContext());
            List<CompletableFuture<String>> 作業 = 操作.stream()
                    .map(一つ -> CompletableFuture.supplyAsync(一つ, ログインしたまま)).toList();
            await().untilAsserted(() -> assertThat(jdbcTemplate.queryForObject("""
                    SELECT count(*) FROM pg_stat_activity
                    WHERE wait_event_type = 'Lock' AND datname = current_database()""", Integer.class)).isEqualTo(2));
            先客.rollback();
            return 作業.stream().map(CompletableFuture::join).toList();
        }
    }

    private String 登録の結果() {
        try {
            登録.登録する(new 出荷番号(番号), new 納品実績(今日, 今日, new 確定要求ID(UUID.randomUUID())));
            return "登録した";
        } catch (登録済み 違反) {
            return 違反.getMessage();
        }
    }

    private void 何も残っていない() {
        assertThat(払出()).isEmpty();
        assertThat(監査ログ()).isEmpty();
        assertThat(出荷()).isEqualTo("出荷指示 1 test test");
        assertThat(受注明細()).isEqualTo("出荷指示済 1 test");
    }

    private ResultActions 登録する(LocalDate 出荷日, LocalDate 納品日) throws Exception {
        return 送る(出荷日.toString(), 納品日.toString(), UUID.randomUUID().toString());
    }

    private ResultActions 送る(String 出荷日, String 納品日, String 要求) throws Exception {
        return mvc.perform(post(一覧 + "/" + 番号).with(csrf()).param("request", 要求)
                .param("shippedOn", 出荷日).param("deliveredOn", 納品日));
    }

    private String 画面(String パス) throws Exception {
        return mvc.perform(get(パス)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private String 受注明細() {
        return jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', "ステータス", "バージョン", "更新者") FROM "受注明細データ" WHERE "受注番号" = ?""",
                String.class, 受注);
    }

    private String 出荷() {
        return jdbcTemplate.queryForObject("""
                SELECT concat_ws(' ', s."出荷日", s."納品日", s."ステータス", s."バージョン", s."更新者",
                                 m."実績数量"::int, m."更新者")
                FROM "出荷データ" s JOIN "出荷明細データ" m ON m."出荷番号" = s."出荷番号" WHERE s."出荷番号" = ?""",
                String.class, 番号);
    }

    private List<String> 払出() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', u."受払連番", u."在庫増減数"::int, u."引当増減数"::int, m."出荷行番号", u."作成者")
                FROM "在庫受払データ" u JOIN "出荷明細データ" m ON m."ID" = u."出荷明細ID" WHERE m."出荷番号" = ?""",
                String.class, 番号);
    }

    private List<String> 在庫() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "在庫数量"::int, "引当済数"::int) FROM "在庫残高" WHERE "品目コード" = ?""",
                String.class, 目印);
    }

    private List<String> 監査ログ() {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "ログインID", "操作", "結果", "備考") FROM "監査ログデータ"
                WHERE "テーブル名" = '出荷データ' AND "レコードID" = ?""", String.class, 番号);
    }
}
