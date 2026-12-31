package com.example.accounting.performance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.accounting.database.AccountingDatabase;
import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.application.仕訳の訂正;
import com.example.accounting.journal.application.訂正の指示;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.period.application.会計年度の作成;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.画面の呼び出し;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.context.WebApplicationContext;

/**
 * 性能の基準（非機能要件 NFR-P）を、5 年分のデータ（仕訳 18 万 7,500 件、貸借明細 75 万行）で確かめる。
 * 時間がかかるので check には入れず、performanceTest で実行する。結果は build/performance.md に書く。
 */
@Tag("performance")
@SpringBootTest
@Import(仕訳の準備.class)
class 性能基準PostgresTest {

    private static final 操作者 経理 = new 操作者("keiri");
    private static final int 仕訳の件数 = 187_500;
    private static final int 繰り返し = 5;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private 仕訳の準備 準備;

    @Autowired
    private 会計年度の作成 年度の作成;

    @Autowired
    private 下書きの保存 保存;

    @Autowired
    private 仕訳の確定 確定;

    @Autowired
    private 仕訳の訂正 訂正;

    @DynamicPropertySource
    static void 接続先(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", AccountingDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> AccountingDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> AccountingDatabase.APP_PASSWORD);
    }

    @AfterEach
    void 記録を戻す() throws SQLException {
        AccountingDatabase.記録を戻す();
    }

    @Test
    void 五年分のデータで_応答の時間が基準に収まる() throws Exception {
        データを作る();
        List<測定> 結果 = Stream.concat(仕訳一覧を測る().stream(), ほかを測る().stream()).toList();
        書き出す(結果);

        assertThat(結果).allMatch(測定::基準に収まる, "基準の時間に収まる");
    }

    private List<測定> 仕訳一覧を測る() throws Exception {
        return List.of(
                画面("NFR-P-05 仕訳一覧（初期表示）", 1_000, get("/journals")),
                画面("NFR-P-05 仕訳一覧（1 か月）", 1_000, get("/journals?from=2031-01-01&to=2031-01-31")),
                画面("NFR-P-05 仕訳一覧（科目、全期間）", 1_000, get("/journals?account=11410")),
                画面("NFR-P-05 仕訳一覧（取引先、全期間）", 1_000, get("/journals?partner=C-001")),
                画面("NFR-P-05 仕訳一覧（状態、全期間）", 1_000, get("/journals?status=確定")),
                画面("NFR-P-05 仕訳一覧（摘要、全期間）", 1_000, get("/journals?description=取引 1000")),
                画面("NFR-P-05 仕訳一覧（製品、全期間）", 1_000, get("/journals?product=P-001")),
                画面("NFR-P-05 仕訳一覧（金額、全期間）", 1_000, get("/journals?min=19000")),
                画面("NFR-P-05 仕訳一覧（金額、全期間の後ろのページ）", 1_000, get("/journals?min=19000&page=100")),
                画面("NFR-P-05 仕訳一覧（金額、1 か月）", 1_000, get("/journals?min=19000&from=2031-01-01&to=2031-01-31")));
    }

    private List<測定> ほかを測る() throws Exception {
        return List.of(
                画面("NFR-P-06 総勘定元帳（製品、1 年）", 2_000,
                        get("/ledger?account=11410&product=P-001&from=2030-04-01&to=2031-03-31")),
                画面("NFR-P-06 総勘定元帳（1 か月）", 2_000, get("/ledger?account=11410&from=2031-03-01&to=2031-03-31")),
                画面("NFR-P-06 総勘定元帳（1 年）", 2_000, get("/ledger?account=11410&from=2030-04-01&to=2031-03-31")),
                画面("NFR-P-07 試算表（月次）", 2_000, get("/trial-balance?from=2031-03-01&to=2031-03-31")),
                画面("NFR-P-07 試算表（累計）", 2_000, get("/trial-balance?from=2030-04-01&to=2031-03-31")),
                画面("NFR-P-08 貸借対照表", 3_000, get("/financial-statements?to=2031-03-31")),
                画面("NFR-P-08 損益計算書（累計）", 3_000,
                        get("/financial-statements?to=2031-03-31&view=損益計算書&span=累計")),
                画面("NFR-P-09 月次締めの画面", 3_000, get("/closing/2027/1")),
                画面("NFR-P-11 総勘定元帳の CSV（1 年）", 10_000,
                        get("/ledger.csv?account=11410&from=2030-04-01&to=2031-03-31")),
                画面("NFR-P-11 仕訳の CSV（1 か月）", 10_000, get("/journals.csv?from=2031-01-01&to=2031-01-31")),
                画面("NFR-P-02 下書きの保存", 500, this::下書き),
                画面("NFR-P-03 仕訳の確定", 1_000, this::確定する),
                画面("NFR-P-04 仕訳の訂正", 1_000, this::訂正する),
                一回("NFR-P-09 締めの申請", 3_000, () -> 呼ぶ(post("/closing/2027/1/request")
                        .param("withoutOpeningBalance", "true").with(csrf()))));
    }

    private void データを作る() throws SQLException {
        準備.用意する();
        準備.費用の科目を足す();
        IntStream.rangeClosed(2029, 2031).forEach(年 -> 年度の作成.作る(LocalDate.of(年, 4, 1), 経理));
        try (Connection owner = AccountingDatabase.connectAsOwner()) {
            JdbcTemplate 所有者 = new JdbcTemplate(new SingleConnectionDataSource(owner, true));
            仕訳の例.内訳のマスタを用意する(所有者);
            // 大量の行を入れる間だけ、トリガーと外部キーの検査を止める。
            所有者.execute("SET session_replication_role = replica");
            仕訳を入れる(所有者);
            明細を入れる(所有者);
            残高を入れる(所有者);
            所有者.execute("SET session_replication_role = origin");
            所有者.execute("ANALYZE");
            assertThat(所有者.queryForObject("SELECT COUNT(*) FROM \"仕訳貸借明細\"", Integer.class))
                    .isEqualTo(仕訳の件数 * 4);
        }
    }

    private static void 仕訳を入れる(JdbcTemplate 所有者) {
        所有者.execute("""
                INSERT INTO "仕訳" ("ID", "仕訳番号", "起票日", "入力日", "決算期", "月度", "仕訳区分", "仕訳状態", "摘要",
                                    "決算仕訳フラグ", "入力者ID", "確定者ID", "確定日時", "作成者", "更新者")
                SELECT g, 'J-' || EXTRACT(YEAR FROM d - INTERVAL '3 month') || '-' || (500000 + g), d, d,
                       EXTRACT(YEAR FROM d - INTERVAL '3 month'), EXTRACT(MONTH FROM d - INTERVAL '3 month'),
                       '通常', '確定', '取引 ' || g, 0, u."利用者ID", u."利用者ID", d, 'keiri', 'keiri'
                FROM (SELECT g, DATE '2027-04-01' + ((g - 1)::BIGINT * 1827 / 件数)::INTEGER AS d
                      FROM generate_series(1, 件数) g) s
                CROSS JOIN (SELECT "利用者ID" FROM "利用者マスタ" WHERE "ログインID" = 'keiri') u
                """.replace("件数", String.valueOf(仕訳の件数)));
        所有者.execute("SELECT setval(pg_get_serial_sequence('\"仕訳\"', 'ID'), " + 仕訳の件数 + ")");
    }

    private static void 明細を入れる(JdbcTemplate 所有者) {
        所有者.execute("""
                INSERT INTO "仕訳明細" ("仕訳ID", "仕訳行番号", "作成者", "更新者")
                SELECT "ID", n, 'keiri', 'keiri' FROM "仕訳" CROSS JOIN generate_series(1, 2) n
                """);
        所有者.execute("""
                INSERT INTO "仕訳貸借明細" ("仕訳ID", "仕訳行番号", "仕訳行貸借区分", "勘定科目コード", "取引先コード",
                    "製品コード", "仕訳金額", "課税取引コード", "消費税率", "作成者", "更新者")
                SELECT j."ID", n, s.side::"仕訳行貸借区分",
                       CASE WHEN s.side = '借方' THEN CASE WHEN n = 1 THEN '11410' ELSE '62100' END
                            ELSE CASE WHEN n = 1 THEN '41110' ELSE '21510' END END,
                       CASE WHEN s.side = '借方' AND n = 1 AND j."ID" % 3 = 0 THEN 'C-001' END,
                       CASE WHEN n = 1 AND j."ID" % 5 = 0 THEN 'P-001' END,
                       1000 + j."ID" % 9000, '99', 0, 'keiri', 'keiri'
                FROM "仕訳" j CROSS JOIN generate_series(1, 2) n CROSS JOIN (VALUES ('借方'), ('貸方')) s(side)
                """);
    }

    private static void 残高を入れる(JdbcTemplate 所有者) {
        所有者.execute("""
                INSERT INTO "月次勘定科目残高" ("決算期", "月度", "勘定科目コード", "取引先コード", "製品コード", "決算仕訳フラグ",
                    "借方金額", "貸方金額", "作成者", "更新者")
                SELECT j."決算期", j."月度", d."勘定科目コード", COALESCE(d."取引先コード", ''), COALESCE(d."製品コード", ''), 0,
                       SUM(CASE WHEN d."仕訳行貸借区分" = '借方' THEN d."仕訳金額" ELSE 0 END),
                       SUM(CASE WHEN d."仕訳行貸借区分" = '貸方' THEN d."仕訳金額" ELSE 0 END), 'keiri', 'keiri'
                FROM "仕訳貸借明細" d JOIN "仕訳" j ON j."ID" = d."仕訳ID"
                GROUP BY j."決算期", j."月度", d."勘定科目コード", COALESCE(d."取引先コード", ''),
                    COALESCE(d."製品コード", '')
                """);
    }

    private int 下書き() {
        return 保存.保存する(new 保存要求ID(UUID.randomUUID().toString()), 仕訳の例.税込の売上("2031-03-15", 1_000), 経理)
                .下書き().番号().値();
    }

    private int 確定する() {
        return 確定.確定する(new 仕訳ID(下書き()), 1, new 確定要求ID(UUID.randomUUID().toString()), 経理).番号().値();
    }

    private void 訂正する() {
        訂正.訂正する(new 訂正の指示(new 仕訳ID(確定する()), new 訂正の日付(LocalDate.of(2031, 3, 20)),
                new 訂正理由("性能の確認"), new 訂正要求ID(UUID.randomUUID().toString()), Optional.empty()), 経理);
    }

    private void 呼ぶ(MockHttpServletRequestBuilder 要求) throws Exception {
        var 応答 = 画面の呼び出し.用意する(context).perform(要求.with(user("keiri"))).andReturn().getResponse();
        assertThat(応答.getStatus()).isBetween(200, 399);
    }

    private 測定 画面(String 名前, long 基準, MockHttpServletRequestBuilder 要求) throws Exception {
        return 画面(名前, 基準, () -> 呼ぶ(要求));
    }

    /** 1 回目は準備の時間が入るので除き、続く回の最も遅い時間を採る。 */
    private static 測定 画面(String 名前, long 基準, 操作 対象) throws Exception {
        対象.実行();
        long 最長 = 0;
        for (int 回 = 0; 回 < 繰り返し; 回++) {
            最長 = Math.max(最長, 時間(対象));
        }
        return new 測定(名前, 基準, 最長);
    }

    private static 測定 一回(String 名前, long 基準, 操作 対象) throws Exception {
        return new 測定(名前, 基準, 時間(対象));
    }

    private static long 時間(操作 対象) throws Exception {
        long 開始 = System.nanoTime();
        対象.実行();
        return Duration.ofNanos(System.nanoTime() - 開始).toMillis();
    }

    private static void 書き出す(List<測定> 結果) throws IOException {
        Files.writeString(Path.of("build", "performance.md"), String.join("\n",
                結果.stream().map(測定::行).toList()), StandardCharsets.UTF_8);
    }

    /** 測る操作。画面の呼び出しは検査例外を投げる。 */
    @FunctionalInterface
    private interface 操作 {

        void 実行() throws Exception;
    }

    private record 測定(String 名前, long 基準, long 実測) {

        boolean 基準に収まる() {
            return 実測 <= 基準;
        }

        String 行() {
            return "| %s | %,d ms | %,d ms |".formatted(名前, 基準, 実測);
        }
    }
}
