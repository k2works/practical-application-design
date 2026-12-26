package com.example.productionmanagement.database;

import org.springframework.jdbc.core.JdbcTemplate;

/** テストで使う設備を用意する。設備を登録する画面は Bolt 3 で作る。 */
public final class 設備の用意 {

    private 設備の用意() {
    }

    /** 3 つの工程に 1 台ずつ、「目印-工程コード」のコードで足す。 */
    public static void 工程ごとの設備(JdbcTemplate jdbcTemplate, String 目印) {
        for (String 工程 : new String[] {"PRESS", "ASM", "FINISH"}) {
            jdbcTemplate.update("""
                    INSERT INTO "設備マスタ" ("設備コード", "設備名", "工程コード", "段取あり", "作成者", "更新者")
                    VALUES (?, ?, ?, ?, 'test', 'test') ON CONFLICT DO NOTHING""",
                    目印 + "-" + 工程, "設備 " + 目印 + " " + 工程, 工程, "PRESS".equals(工程));
        }
    }
}
