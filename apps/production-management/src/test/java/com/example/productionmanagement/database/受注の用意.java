package com.example.productionmanagement.database;

import org.springframework.jdbc.core.JdbcTemplate;

/** テストで使う、ロットを作る前の受注を用意する。 */
public final class 受注の用意 {

    private 受注の用意() {
    }

    /** 3 つの工程を持つ製品と、100 個の受注を足す。目印を、製品、顧客、受注番号（SO-目印）のコードに使う。 */
    public static void 製品と受注(JdbcTemplate jdbcTemplate, String 目印, String 製品名, String 納期) {
        顧客の用意.月次依頼の顧客(jdbcTemplate, 目印, "卸売企業", "卸売企業の倉庫");
        jdbcTemplate.update("""
                INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "作成者", "更新者")
                VALUES (?, ?, '製品', 'プレス加工製品', 'アルミ', 'PCS', 'test', 'test')""", 目印, 製品名);
        jdbcTemplate.update("""
                INSERT INTO "工程表" ("品目コード", "工順", "工程コード", "作成者", "更新者")
                VALUES (?, 1, 'PRESS', 'test', 'test'), (?, 2, 'ASM', 'test', 'test'),
                       (?, 3, 'FINISH', 'test', 'test')""",
                目印, 目印, 目印);
        jdbcTemplate.update("""
                INSERT INTO "受注データ" ("受注番号", "取引先コード", "受注日", "発注方式", "作成者", "更新者")
                VALUES (?, ?, '2027-01-04', '月次依頼', 'test', 'test')""", "SO-" + 目印, 目印);
        jdbcTemplate.update("""
                INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期",
                                              "納品先番号", "作成者", "更新者")
                VALUES (?, 1, ?, ?, 100, CAST(? AS DATE), 1, 'test', 'test')""", "SO-" + 目印, 目印, 目印, 納期);
    }
}
