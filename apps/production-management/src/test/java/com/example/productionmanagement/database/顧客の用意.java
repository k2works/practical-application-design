package com.example.productionmanagement.database;

import org.springframework.jdbc.core.JdbcTemplate;

/** テストで使う顧客を、画面を通さずに用意する。 */
public final class 顧客の用意 {

    private 顧客の用意() {
    }

    public static void 月次依頼の顧客(JdbcTemplate jdbcTemplate, String コード, String 名称, String 納品先) {
        取引先(jdbcTemplate, コード, 名称);
        jdbcTemplate.update("""
                INSERT INTO "納品先マスタ" ("取引先コード", "納品先番号", "納品先名", "作成者", "更新者")
                VALUES (?, 1, ?, 'test', 'test') ON CONFLICT DO NOTHING""", コード, 納品先);
        jdbcTemplate.update("""
                INSERT INTO "顧客マスタ" ("取引先コード", "顧客区分", "発注方式", "納期条件区分", "既定納品先番号", "作成者", "更新者")
                VALUES (?, '卸売企業', '月次依頼', '納品指定日', 1, 'test', 'test') ON CONFLICT DO NOTHING""", コード);
    }

    public static void 週次発注の顧客(JdbcTemplate jdbcTemplate, String コード, String 名称) {
        取引先(jdbcTemplate, コード, 名称);
        jdbcTemplate.update("""
                INSERT INTO "顧客マスタ" ("取引先コード", "顧客区分", "発注方式", "納期条件区分", "納期日数", "作成者", "更新者")
                VALUES (?, 'X社PB', '週次発注', '発注日起算', 7, 'test', 'test')""", コード);
    }

    public static void 納品先を足す(JdbcTemplate jdbcTemplate, String コード, int 番号, String 納品先) {
        jdbcTemplate.update("""
                INSERT INTO "納品先マスタ" ("取引先コード", "納品先番号", "納品先名", "作成者", "更新者")
                VALUES (?, ?, ?, 'test', 'test')""", コード, 番号, 納品先);
    }

    private static void 取引先(JdbcTemplate jdbcTemplate, String コード, String 名称) {
        jdbcTemplate.update("""
                INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分", "作成者", "更新者")
                VALUES (?, ?, '得意先', 'test', 'test') ON CONFLICT DO NOTHING""", コード, 名称);
    }
}
