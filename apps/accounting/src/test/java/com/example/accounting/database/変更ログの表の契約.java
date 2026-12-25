package com.example.accounting.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Test;

/** 同じマイグレーションで、H2 と PostgreSQL の表が同じに振る舞うことを確かめる（ADR-009）。 */
interface 変更ログの表の契約 {

    /** 値の誤りを表す SQLSTATE の分類。表がない誤り（42）と区別する。 */
    String INVALID_VALUE = "22";

    Connection 接続する() throws SQLException;

    @Test
    default void 変更ログを追記できる() throws SQLException {
        assertThat(追記する("UPDATE")).isEqualTo(1);
    }

    @Test
    default void 決めていない操作種別は追記できない() {
        assertThatThrownBy(() -> 追記する("UPSERT")).isInstanceOfSatisfying(SQLException.class,
                e -> assertThat(e.getSQLState()).startsWith(INVALID_VALUE));
    }

    private int 追記する(String 操作種別) throws SQLException {
        try (Connection connection = 接続する(); Statement statement = connection.createStatement()) {
            return statement.executeUpdate("""
                    INSERT INTO "変更ログ" ("テーブル名", "レコードキー", "操作種別", "操作後データ",
                        "操作日時", "操作者", "作成者", "更新者")
                    VALUES ('勘定科目マスタ', '11110', '<操作種別>', '{"勘定科目名": "現金"}',
                        CURRENT_TIMESTAMP, 'test', 'test', 'test')""".replace("<操作種別>", 操作種別));
        }
    }
}
