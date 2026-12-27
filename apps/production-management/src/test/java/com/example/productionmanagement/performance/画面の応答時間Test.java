package com.example.productionmanagement.performance;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.設備の用意;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 5 年分のデータ量（NFR-P-22。受注明細 1.5 万行、ロット工程 5.5 万行、工程実績 6.5 万行、受払 30 万行）で、
 * 画面のサーバー側の応答時間（p95）が目標に収まることを確かめる。ネットワークと端末の時間は含まない。
 */
@Tag("performance")
@SpringBootTest
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@WithMockUser(username = "admin", roles = "管理者")
class 画面の応答時間Test {

    private static final Logger ログ = LoggerFactory.getLogger(画面の応答時間Test.class);
    private static final int 回数 = 20;

    private final SoftAssertions 目標超え = new SoftAssertions();
    private final LocalDate 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo"));
    private final LocalDate 月曜 = 今日.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"営業", "生産管理課", "製造課", "品質管理課", "管理者"})
    void 五年分のデータ量でも_画面は目標の時間で返る() throws Exception {
        データを入れる();

        測る("NFR-P-02 生産指示", "/work-instructions/" + 今日, 1_000);
        測る("NFR-P-05 受注残と在庫の突合", "/order-balance/PERF-1", 2_000);
        測る("NFR-P-06 生産計画", "/production-plans/" + 月曜, 2_000);
        測る("NFR-P-08 進捗ボード", "/progress?date=" + 今日, 3_000);
        測る("NFR-P-09 指標", "/indicators?date=" + 今日, 3_000);
        測る("NFR-P-11 製品在庫一覧", "/stocks", 1_000);
        測る("受注一覧（目標なし。3 秒を上限にする）", "/orders", 3_000);
        目標超え.assertAll();
    }

    private void 測る(String 名前, String url, long 目標) throws Exception {
        mvc.perform(get(url)).andExpect(status().isOk());
        long[] 時間 = new long[回数];
        for (int 回 = 0; 回 < 回数; 回++) {
            long 始め = System.nanoTime();
            mvc.perform(get(url)).andExpect(status().isOk());
            時間[回] = (System.nanoTime() - 始め) / 1_000_000;
        }
        Arrays.sort(時間);
        long p95 = 時間[回数 * 95 / 100 - 1];
        ログ.info("計測 {} p95={}ms 目標={}ms", 名前, p95, 目標);
        目標超え.assertThat(p95).as(名前).isLessThanOrEqualTo(目標);
    }

    private void データを入れる() {
        マスタを入れる();
        受注を入れる();
        ロットを入れる();
        実績を入れる();
        出荷と受払を入れる();
        jdbcTemplate.execute("ANALYZE");
    }

    private void マスタを入れる() {
        設備の用意.工程ごとの設備(jdbcTemplate, "PERF");
        jdbcTemplate.execute("""
                INSERT INTO "担当者マスタ" ("担当者コード", "担当者名", "部門コード", "作成者", "更新者")
                VALUES ('PERF-WK', '担当', '200', 'perf', 'perf');
                INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "作成者", "更新者")
                SELECT 'PERF-' || n, '製品 ' || n, '製品', 'プレス加工製品', 'アルミニウム', 'PCS', 'perf', 'perf'
                FROM generate_series(1, 300) n;
                INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分", "作成者", "更新者")
                SELECT 'PERF-C' || n, '顧客 ' || n, '得意先', 'perf', 'perf' FROM generate_series(1, 30) n;
                INSERT INTO "納品先マスタ" ("取引先コード", "納品先番号", "納品先名", "作成者", "更新者")
                SELECT 'PERF-C' || n, 1, '倉庫', 'perf', 'perf' FROM generate_series(1, 30) n;
                INSERT INTO "顧客マスタ" ("取引先コード", "顧客区分", "発注方式", "納期条件区分", "既定納品先番号",
                                          "作成者", "更新者")
                SELECT 'PERF-C' || n, '卸売企業', '月次依頼', '納品指定日', 1, 'perf', 'perf'
                FROM generate_series(1, 30) n;

                """);
    }

    private void 受注を入れる() {
        jdbcTemplate.execute("""
                -- 受注は 4 行ずつ。新しい 500 行だけが、まだ納品していない。
                INSERT INTO "受注データ" ("受注番号", "取引先コード", "受注日", "発注方式", "作成者", "更新者")
                SELECT 'PERF-' || n, 'PERF-C' || (n % 30 + 1), CURRENT_DATE - (1825 - n * 1825 / 3750), '月次依頼',
                       'perf', 'perf'
                FROM generate_series(0, 3749) n;
                INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期",
                                              "納品先番号", "ステータス", "作成者", "更新者")
                SELECT 'PERF-' || (i / 4), i % 4 + 1, 'PERF-C' || (i / 4 % 30 + 1), 'PERF-' || (i % 300 + 1), 100,
                       CURRENT_DATE - (1825 - i * 1825 / 15000) + 14, 1,
                       CAST(CASE WHEN i < 14500 THEN '納品済' WHEN i < 14700 THEN '引当済'
                                 WHEN i < 14900 THEN '計画済' ELSE '受注済' END AS "受注明細ステータス"),
                       'perf', 'perf'
                FROM generate_series(0, 14999) i;

                """);
    }

    private void ロットを入れる() {
        jdbcTemplate.execute("""
                -- ロットは 18,300 件（工程 54,900 行）。新しい 300 件が、今週の前後に指示済で残る。
                INSERT INTO "作業指示データ" ("作業指示番号", "作業指示日", "品目コード", "作業指示数", "場所コード",
                                              "ステータス", "作成者", "更新者")
                SELECT 'PL-' || j, CURRENT_DATE - (1825 - j * 1825 / 18300), 'PERF-' || (j % 300 + 1), 100,
                       'WH-PRODUCT',
                       CAST(CASE WHEN j < 18000 THEN '検査済' ELSE '指示済' END AS "作業指示ステータス"),
                       'perf', 'perf'
                FROM generate_series(0, 18299) j;
                INSERT INTO "作業指示受注対応データ" ("作業指示番号", "受注明細ID", "対応数量", "作成者", "更新者")
                SELECT 'PL-' || m.i, m."ID", 100, 'perf', 'perf'
                FROM (SELECT "ID", row_number() OVER (ORDER BY "ID") - 1 AS i FROM "受注明細データ"
                      WHERE "受注番号" LIKE 'PERF-%') m;
                INSERT INTO "作業指示明細データ" ("作業指示番号", "工順", "工程コード", "予定日", "設備コード", "段取順",
                                                  "作成者", "更新者")
                SELECT 'PL-' || s.j, s.k, s.code, s.day, 'PERF-' || s.code,
                       row_number() OVER (PARTITION BY s.code, s.day ORDER BY s.j), 'perf', 'perf'
                FROM (SELECT j, k, (ARRAY['PRESS', 'ASM', 'FINISH'])[k] AS code,
                             CASE WHEN j < 18000 THEN CURRENT_DATE - (1825 - j * 1825 / 18300)
                                  ELSE CURRENT_DATE + (j - 18100) / 20 END AS day
                      FROM generate_series(0, 18299) j, generate_series(1, 3) k) s;

                """);
    }

    private void 実績を入れる() {
        jdbcTemplate.execute("""
                -- 実績は、作り終えたロットの 3 工程と、その一部の着手で 6.5 万行。
                INSERT INTO "工程実績データ" ("実績番号", "作業指示番号", "工順", "実績連番", "実績区分", "加工数",
                                              "段取時間", "発生日時", "入力日時", "担当者コード", "確定要求ID",
                                              "作成者", "更新者")
                SELECT 'PR-' || j || '-' || k, 'PL-' || j, k, 1, '完了', 100, CASE WHEN k = 1 THEN 30 END,
                       CURRENT_DATE - (1825 - j * 1825 / 18300), CURRENT_DATE - (1825 - j * 1825 / 18300),
                       'PERF-WK', gen_random_uuid(), 'perf', 'perf'
                FROM generate_series(0, 17999) j, generate_series(1, 3) k;
                INSERT INTO "工程実績データ" ("実績番号", "作業指示番号", "工順", "実績連番", "実績区分", "発生日時",
                                              "入力日時", "担当者コード", "確定要求ID", "作成者", "更新者")
                SELECT 'PS-' || j, 'PL-' || j, 1, 2, '着手', CURRENT_DATE - (1825 - j * 1825 / 18300),
                       CURRENT_DATE - (1825 - j * 1825 / 18300), 'PERF-WK', gen_random_uuid(), 'perf', 'perf'
                FROM generate_series(0, 10999) j;

                """);
    }

    private void 出荷と受払を入れる() {
        jdbcTemplate.execute("""
                INSERT INTO "在庫情報" ("場所コード", "品目コード", "在庫開始日", "作成者", "更新者")
                SELECT 'WH-PRODUCT', 'PERF-' || n, CURRENT_DATE - 1825, 'perf', 'perf' FROM generate_series(1, 300) n;
                INSERT INTO "受注引当データ" ("受注明細ID", "在庫ID", "引当数量", "引当契機", "引当要求ID",
                                              "作成者", "更新者")
                SELECT m."ID", s."ID", 100, (enum_range(NULL::"引当契機"))[1], gen_random_uuid(), 'perf', 'perf'
                FROM "受注明細データ" m JOIN "在庫情報" s ON s."品目コード" = m."品目コード"
                WHERE m."受注番号" LIKE 'PERF-%' AND m."ステータス" IN ('納品済', '引当済');
                INSERT INTO "出荷データ" ("出荷番号", "取引先コード", "納品先番号", "出荷予定日", "出荷日", "納品日",
                                          "ステータス", "納品要求ID", "作成者", "更新者")
                SELECT 'PS-' || m."ID", m."取引先コード", 1, m."納期", m."納期", m."納期", '納品済', gen_random_uuid(),
                       'perf', 'perf'
                FROM "受注明細データ" m WHERE m."受注番号" LIKE 'PERF-%' AND m."ステータス" = '納品済';
                INSERT INTO "出荷明細データ" ("出荷番号", "出荷行番号", "受注明細ID", "受注引当ID", "品目コード",
                                              "指示数量", "実績数量", "作成者", "更新者")
                SELECT 'PS-' || m."ID", 1, m."ID", a."ID", m."品目コード", 100, 100, 'perf', 'perf'
                FROM "受注明細データ" m JOIN "受注引当データ" a ON a."受注明細ID" = m."ID"
                WHERE m."受注番号" LIKE 'PERF-%' AND m."ステータス" = '納品済';

                -- 受払は 30 万行。
                INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時",
                                              "作成者", "更新者")
                SELECT s."ID", n, '移行', 1, 0, CURRENT_DATE - (1825 - n * 1825 / 1000), 'perf', 'perf'
                FROM "在庫情報" s, generate_series(1, 1000) n WHERE s."品目コード" LIKE 'PERF-%';
                """);
    }
}
