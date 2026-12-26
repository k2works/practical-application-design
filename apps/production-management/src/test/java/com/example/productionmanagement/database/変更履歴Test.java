package com.example.productionmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** 更新の前後の値を、DB が自動で残す（データモデル 9.3）。共有の DB を変えないよう、すべて取り消す。 */
class 変更履歴Test {

    private static final String 単位を変える = """
            UPDATE "単位マスタ" SET "単位名" = '変更後', "更新者" = 'yamada' WHERE "単位コード" = 'PCS'""";
    private static final String 件数 = """
            SELECT count(*) FROM "変更履歴データ" WHERE "変更者" = 'yamada'""";

    private Connection connection;

    @BeforeEach
    void つなぐ() throws SQLException {
        connection = ProductionDatabase.connectAsApp();
        connection.setAutoCommit(false);
    }

    @AfterEach
    void 取り消して閉じる() throws SQLException {
        connection.rollback();
        connection.close();
    }

    @Test
    void 更新すると_前後の値と操作した人が残る() throws SQLException {
        実行する(単位を変える);

        assertThat(読む("""
                SELECT concat_ws(' ', "テーブル名", "レコードID", "操作種別", "変更前データ" ->> '単位名',
                                 "変更後データ" ->> '単位名', "作成者",
                                 "変更日時" = CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo')
                FROM "変更履歴データ" WHERE "変更者" = 'yamada'"""))
                .isEqualTo("単位マスタ PCS UPDATE 個 変更後 yamada t");
    }

    @Test
    void 複数の列で決まる行は_値をつないで示す() throws SQLException {
        実行する("""
                INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分", "作成者", "更新者")
                VALUES ('HIST-T', 'A', '得意先', 'test', 'test')""");
        実行する("""
                INSERT INTO "納品先マスタ" ("取引先コード", "納品先番号", "納品先名", "作成者", "更新者")
                VALUES ('HIST-T', 2, '倉庫', 'test', 'test')""");

        実行する("UPDATE \"納品先マスタ\" SET \"更新者\" = 'yamada' WHERE \"取引先コード\" = 'HIST-T'");

        assertThat(読む("SELECT \"レコードID\" FROM \"変更履歴データ\" WHERE \"変更者\" = 'yamada'"))
                .isEqualTo("HIST-T/2");
    }

    @Test
    void 更新を取り消すと_履歴も残らない() throws SQLException {
        実行する(単位を変える);
        connection.rollback();

        assertThat(読む(件数)).isEqualTo("0");
    }

    @Test
    void パスワードのハッシュは残さない() throws SQLException {
        実行する("UPDATE \"利用者マスタ\" SET \"パスワードハッシュ\" = 'x', \"更新者\" = 'yamada' WHERE \"ログインID\" = 'admin'");

        assertThat(読む(件数)).isEqualTo("1");
        assertThat(読む("""
                SELECT count(*) FROM "変更履歴データ"
                WHERE "変更者" = 'yamada' AND ("変更前データ" ? 'パスワードハッシュ' OR "変更後データ" ? 'パスワードハッシュ')"""))
                .isEqualTo("0");
    }

    /** 追記のみの表は行そのものが履歴になり、採番履歴データは最後の番号を持つだけなので、対象にしない。 */
    @Test
    void 更新を許すすべての表が対象になっている() throws SQLException {
        assertThat(読む("""
                SELECT string_agg(c.relname, '、' ORDER BY c.relname)
                FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
                WHERE n.nspname = 'public' AND c.relkind = 'r'
                  AND c.relname NOT IN ('flyway_schema_history', '採番履歴データ')
                  AND coalesce(obj_description(c.oid), '') NOT LIKE '%[append-only]'
                  AND NOT EXISTS (SELECT 1 FROM pg_trigger t JOIN pg_proc p ON p.oid = t.tgfoid
                                  WHERE t.tgrelid = c.oid AND t.tgenabled = 'O' AND p.proname = '変更履歴を残す')"""))
                .as("変更履歴を残さない表").isNull();
    }

    private void 実行する(String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    private String 読む(String sql) throws SQLException {
        try (Statement statement = connection.createStatement(); ResultSet row = statement.executeQuery(sql)) {
            return row.next() ? row.getString(1) : "";
        }
    }
}
