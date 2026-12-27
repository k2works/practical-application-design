package com.example.productionmanagement.demo;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

/** デモの業務データは、起動した日を基準に日付を決める。どの日に起動しても、同じ進み具合になることを確かめる。 */
class デモの業務データTest {

    private static final String 名前 = "demo_dates";
    private static final String 業務の表 = """
            "受注データ", "受注明細データ", "作業指示データ", "作業指示明細データ", "作業指示受注対応データ",
            "生産計画データ", "計画版明細データ", "工程実績データ", "工程検査データ", "在庫情報", "受注引当データ",
            "在庫受払データ", "出荷データ", "出荷明細データ", "採番履歴データ"\
            """;

    @BeforeAll
    static void 用意する() {
        ProductionDatabase.デモの設定(名前);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "2027-03-01", "2027-03-02", "2027-03-03", "2027-03-04", "2027-03-05", "2027-03-06", "2027-03-07",
        "2026-12-31", "2027-01-01", "2028-02-29"})
    void どの日に起動しても_同じ進み具合で矛盾がない(LocalDate 今日) throws SQLException, IOException {
        try (Connection 接続 = ProductionDatabase.connectAsOwner(名前)) {
            JdbcTemplate 表 = new JdbcTemplate(new SingleConnectionDataSource(接続, true));
            作り直す(表, 今日);

            assertThat(件数(表, "\"ステータス\"", "作業指示データ")).isEqualTo(Map.of(
                    "計画", 2L, "指示済", 3L, "仕掛", 2L, "仕上完了", 2L, "検査済", 6L));
            assertThat(件数(表, "\"ステータス\"", "受注明細データ")).isEqualTo(Map.of(
                    "受注済", 6L, "計画済", 9L, "引当済", 2L, "出荷指示済", 1L, "納品済", 3L));
            assertThat(今日の未完了の工程(表, 今日)).containsExactlyInAnyOrder("PRESS", "PRESS", "ASM", "FINISH");
            // 進捗ボードで遅れを見つける操作のために、数が足りないままの工程を 1 つ残す。
            assertThat(数が足りない工程(表)).containsExactly("FINISH");
            assertThat(矛盾(表, 今日)).isEmpty();
        }
    }

    private static void 作り直す(JdbcTemplate 表, LocalDate 今日) throws IOException {
        表.execute("SET demo.today = '" + 今日 + "'");
        表.execute("TRUNCATE " + 業務の表 + " RESTART IDENTITY CASCADE");
        表.execute(new ClassPathResource("db/seed/demo/V20261226210100__insert_demo_business.sql")
                .getContentAsString(StandardCharsets.UTF_8));
    }

    private static Map<String, Long> 件数(JdbcTemplate 表, String 列, String 名前) {
        return 表.query("SELECT CAST(" + 列 + " AS VARCHAR), COUNT(*) FROM \"" + 名前 + "\" GROUP BY 1",
                (行, _) -> Map.entry(行.getString(1), 行.getLong(2))).stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private static List<String> 今日の未完了の工程(JdbcTemplate 表, LocalDate 今日) {
        return 表.queryForList("""
                SELECT d."工程コード" FROM "作業指示明細データ" d
                WHERE d."予定日" = ? AND NOT EXISTS (
                  SELECT 1 FROM "工程実績データ" r WHERE r."作業指示番号" = d."作業指示番号" AND r."工順" = d."工順")""",
                String.class, 今日);
    }

    private static List<String> 数が足りない工程(JdbcTemplate 表) {
        return 表.queryForList("""
                SELECT d."工程コード" FROM "作業指示明細データ" d
                JOIN "作業指示データ" w USING ("作業指示番号")
                JOIN "工程実績データ" r ON r."作業指示番号" = d."作業指示番号" AND r."工順" = d."工順"
                WHERE r."加工数" < w."作業指示数"
                """, String.class);
    }

    /** 業務の順番や数の決まりに反する行。画面からは作れない形になっていないかを見る。 */
    private static List<String> 矛盾(JdbcTemplate 表, LocalDate 今日) {
        return 表.queryForList("""
                SELECT '未来の実績 ' || "実績番号" FROM "工程実績データ" WHERE CAST("発生日時" AS DATE) >= :今日
                UNION ALL
                SELECT '受注より前のロット ' || w."作業指示番号" FROM "作業指示データ" w
                JOIN "作業指示受注対応データ" c USING ("作業指示番号")
                JOIN "受注明細データ" m ON m."ID" = c."受注明細ID" JOIN "受注データ" j USING ("受注番号")
                WHERE w."作業指示日" < j."受注日" OR w."作業指示日" > :今日 OR c."対応数量" <> m."受注数量"
                UNION ALL
                SELECT '工程の順番 ' || a."作業指示番号" FROM "作業指示明細データ" a
                JOIN "作業指示明細データ" b ON b."作業指示番号" = a."作業指示番号" AND b."工順" = a."工順" + 1
                WHERE b."予定日" < a."予定日"
                UNION ALL
                SELECT '受注日より前の納期 ' || m."受注番号" FROM "受注明細データ" m JOIN "受注データ" j USING ("受注番号")
                WHERE m."納期" < j."受注日" OR j."受注日" > :今日
                UNION ALL
                SELECT '確定日時 ' || p."対象週開始日" FROM "生産計画データ" p WHERE CAST(p."確定日時" AS DATE) >= :今日
                UNION ALL
                SELECT '計画にない指示 ' || d."作業指示番号" FROM "作業指示明細データ" d JOIN "作業指示データ" w USING ("作業指示番号")
                WHERE w."ステータス" <> '計画' AND NOT EXISTS (
                  SELECT 1 FROM "計画版明細データ" v WHERE v."作業指示明細ID" = d."ID")
                UNION ALL
                SELECT '検査前の出荷 ' || s."出荷番号" FROM "出荷データ" s
                WHERE s."出荷日" >= :今日 OR s."納品日" >= :今日 OR s."出荷予定日" < COALESCE(s."出荷日", :今日)
                UNION ALL
                SELECT '在庫数 ' || z."作業指示番号" FROM "在庫残高" z
                JOIN "受注引当データ" h USING ("在庫ID") JOIN "受注明細データ" m ON m."ID" = h."受注明細ID"
                WHERE z."未引当数" <> 0 OR (z."在庫数量" = 0) <> (m."ステータス" = '納品済')
                """.replace(":今日", "DATE '" + 今日 + "'"), String.class);
    }
}
