package com.example.productionmanagement.database;

import java.time.LocalDate;
import org.springframework.jdbc.core.JdbcTemplate;

/** テストで使う、計画を確定した後のロットと担当者を用意する。 */
public final class 確定したロットの用意 {

    private 確定したロットの用意() {
    }

    /** 初日から 1 日ずつ 3 つの工程を予定した、100 個のロット（LT-目印）と、担当者（WK-目印）を足す。 */
    public static void 三つの工程のロット(JdbcTemplate jdbcTemplate, String 目印, LocalDate 初日) {
        受注の用意.製品と受注(jdbcTemplate, 目印, "製品 " + 目印, "2039-12-28");
        設備の用意.工程ごとの設備(jdbcTemplate, 目印);
        jdbcTemplate.update("""
                INSERT INTO "担当者マスタ" ("担当者コード", "担当者名", "部門コード", "作成者", "更新者")
                VALUES (?, ?, '200', 'test', 'test')""", "WK-" + 目印, "担当 " + 目印);
        ロットを足す(jdbcTemplate, 目印, "LT-" + 目印, "指示済", 初日);
    }

    /** 同じ製品のロットを足す。段取順は、同じ設備と日の最後にする。 */
    public static void ロットを足す(JdbcTemplate jdbcTemplate, String 目印, String 番号, String 状態, LocalDate 初日) {
        jdbcTemplate.update("""
                INSERT INTO "作業指示データ" ("作業指示番号", "作業指示日", "品目コード", "作業指示数", "場所コード", "ステータス",
                                              "作成者", "更新者")
                VALUES (?, ?, ?, 100, 'WH-PRODUCT', CAST(? AS "作業指示ステータス"), 'test', 'test')""",
                番号, 初日, 目印, 状態);
        jdbcTemplate.update("""
                INSERT INTO "作業指示受注対応データ" ("作業指示番号", "受注明細ID", "対応数量", "作成者", "更新者")
                SELECT ?, "ID", 100, 'test', 'test' FROM "受注明細データ" WHERE "受注番号" = ?""", 番号, "SO-" + 目印);
        String[] 工程 = {"PRESS", "ASM", "FINISH"};
        for (int 位置 = 0; 位置 < 工程.length; 位置++) {
            String 設備 = 目印 + "-" + 工程[位置];
            jdbcTemplate.update("""
                    INSERT INTO "作業指示明細データ" ("作業指示番号", "工順", "工程コード", "予定日", "設備コード", "段取順",
                                                      "作成者", "更新者")
                    SELECT ?, ?, ?, ?, ?, COALESCE(MAX("段取順"), 0) + 1, 'test', 'test'
                    FROM "作業指示明細データ" WHERE "設備コード" = ? AND "予定日" = ?""",
                    番号, 位置 + 1, 工程[位置], 初日.plusDays(位置), 設備, 設備, 初日.plusDays(位置));
        }
    }

    /** 3 つの工程を 100 個ずつ完了し、検査を待つ状態にする。 */
    public static void 仕上まで完了する(JdbcTemplate jdbcTemplate, String 目印, String 番号) {
        for (int 工順 = 1; 工順 <= 3; 工順++) {
            jdbcTemplate.update("""
                    INSERT INTO "工程実績データ" ("実績番号", "作業指示番号", "工順", "実績連番", "実績区分", "加工数", "段取時間",
                                                  "発生日時", "入力日時", "担当者コード", "確定要求ID", "作成者", "更新者")
                    VALUES (?, ?, ?, 1, '完了', 100, 0, now(), now(), ?, gen_random_uuid(), 'test', 'test')""",
                    番号 + "-" + 工順, 番号, 工順, "WK-" + 目印);
        }
        jdbcTemplate.update("""
                UPDATE "作業指示データ" SET "ステータス" = '仕上完了' WHERE "作業指示番号" = ?""", 番号);
    }
}
