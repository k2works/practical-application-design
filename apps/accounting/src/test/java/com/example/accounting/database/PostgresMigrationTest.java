package com.example.accounting.database;

import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.Tag;

/** 本番と同じ DB 製品に、アプリケーション用の利用者で接続して確かめる。 */
@Tag("postgres")
class PostgresMigrationTest implements 変更ログの表の契約, 初期データと制約の契約 {

    @Override
    public Connection 接続する() throws SQLException {
        return AccountingDatabase.connectAsApp();
    }
}
