package com.example.productionmanagement.database;

import java.time.LocalDate;
import org.springframework.jdbc.core.JdbcTemplate;

/** テストで使う、検査に合格して引き当てた後の受注明細を用意する。 */
public final class 出荷待ちの用意 {

    private 出荷待ちの用意() {
    }

    /** 100 個のロット（LT-目印）の在庫を、全量、受注（SO-目印）の 1 行目に引き当てる。 */
    public static void 引当済の受注明細(JdbcTemplate jdbcTemplate, String 目印) {
        String ロット = "LT-" + 目印;
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, ロット);
        jdbcTemplate.update("""
                INSERT INTO "工程検査データ" ("工程検査番号", "作業指示番号", "検査回", "工程コード", "品目コード", "検査日",
                    "検査担当者コード", "検査数量", "合格数", "不合格数", "判定", "確定要求ID", "作成者", "更新者")
                VALUES (?, ?, 1, 'FINISH', ?, '2039-02-09', ?, 100, 100, 0, '合格', gen_random_uuid(), 'test', 'test')""",
                "IN-" + 目印, ロット, 目印, "WK-" + 目印);
        jdbcTemplate.update("""
                INSERT INTO "在庫情報" ("場所コード", "品目コード", "作業指示番号", "在庫開始日", "作成者", "更新者")
                VALUES ('WH-PRODUCT', ?, ?, '2039-02-09', 'test', 'test')""", 目印, ロット);
        jdbcTemplate.update("""
                INSERT INTO "受注引当データ" ("受注明細ID", "在庫ID", "引当数量", "引当契機", "引当要求ID", "作成者", "更新者")
                SELECT m."ID", z."ID", 100, '検査時自動', gen_random_uuid(), 'test', 'test'
                FROM "受注明細データ" m JOIN "在庫情報" z ON z."品目コード" = m."品目コード" WHERE m."受注番号" = ?""",
                "SO-" + 目印);
        受払を記録する(jdbcTemplate, 目印);
        jdbcTemplate.update("""
                UPDATE "作業指示データ" SET "ステータス" = '検査済' WHERE "作業指示番号" = ?""", ロット);
        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "ステータス" = '引当済' WHERE "受注番号" = ?""", "SO-" + 目印);
    }

    /** 引当済の受注明細に出荷を指示し、出荷番号を返す。 */
    public static String 出荷を指示する(JdbcTemplate jdbcTemplate, String 目印) {
        String 番号 = "SH-" + 目印;
        jdbcTemplate.update("""
                INSERT INTO "出荷データ" ("出荷番号", "取引先コード", "納品先番号", "出荷予定日", "指示要求ID", "作成者", "更新者")
                VALUES (?, ?, 1, '2039-12-26', gen_random_uuid(), 'test', 'test')""", 番号, 目印);
        jdbcTemplate.update("""
                INSERT INTO "出荷明細データ" ("出荷番号", "出荷行番号", "受注明細ID", "受注引当ID", "品目コード", "指示数量",
                                              "作成者", "更新者")
                SELECT ?, 1, h."受注明細ID", h."ID", z."品目コード", 100, 'test', 'test'
                FROM "受注引当データ" h JOIN "在庫情報" z ON z."ID" = h."在庫ID" WHERE z."品目コード" = ?""", 番号, 目印);
        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "ステータス" = '出荷指示済' WHERE "受注番号" = ?""", "SO-" + 目印);
        return 番号;
    }

    private static void 受払を記録する(JdbcTemplate jdbcTemplate, String 目印) {
        jdbcTemplate.update("""
                INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時",
                                              "工程検査番号", "作成者", "更新者")
                SELECT "ID", 1, '検査入庫', 100, 0, now(), ?, 'test', 'test' FROM "在庫情報" WHERE "品目コード" = ?""",
                "IN-" + 目印, 目印);
        jdbcTemplate.update("""
                INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時",
                                              "受注引当ID", "作成者", "更新者")
                SELECT z."ID", 2, '引当', 0, 100, now(), h."ID", 'test', 'test'
                FROM "在庫情報" z JOIN "受注引当データ" h ON h."在庫ID" = z."ID" WHERE z."品目コード" = ?""", 目印);
    }
}
