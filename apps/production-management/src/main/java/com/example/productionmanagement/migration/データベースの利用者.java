package com.example.productionmanagement.migration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.postgresql.PGConnection;

/** 所有者とアプリケーション用の利用者を、マスターの資格情報で用意する。何度実行しても同じ結果になる。 */
final class データベースの利用者 {

    private static final String 作る = """
            SELECT format('CREATE ROLE %I LOGIN', ?)
            WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = ?)""";
    private static final String 所有者の一員になる = "SELECT format('GRANT %I TO CURRENT_USER', ?)";
    private static final String データベースを渡す =
            "SELECT format('ALTER DATABASE %I OWNER TO %I', current_database(), ?)";

    private final Connection 接続;

    private データベースの利用者(Connection 接続) {
        this.接続 = 接続;
    }

    static void 用意する(接続の設定 設定) throws SQLException {
        String 所有者 = 設定.値("PRODMGMT_DB_OWNER_USER");
        String 所有者のパスワード = 設定.値("PRODMGMT_DB_OWNER_PASSWORD");
        String アプリ = 設定.値("PRODMGMT_DB_USER");
        String アプリのパスワード = 設定.値("PRODMGMT_DB_PASSWORD");
        try (Connection 接続 = DriverManager.getConnection(設定.値("PRODMGMT_DB_URL"),
                設定.値("PRODMGMT_DB_MASTER_USER"), 設定.値("PRODMGMT_DB_MASTER_PASSWORD"))) {
            データベースの利用者 利用者 = new データベースの利用者(接続);
            利用者.登録する(所有者, 所有者のパスワード);
            利用者.登録する(アプリ, アプリのパスワード);
            // 所有者に DB を渡す。public スキーマは DB の所有者のものなので、表を作れるのは所有者だけになる。
            利用者.組み立てて実行する(所有者の一員になる, 所有者);
            利用者.組み立てて実行する(データベースを渡す, 所有者);
        }
    }

    private void 登録する(String 名前, String パスワード) throws SQLException {
        組み立てて実行する(作る, 名前, 名前);
        // 手元でハッシュにしてから送るので、平文が DB のログに残らない。
        接続.unwrap(PGConnection.class).alterUserPassword(名前, パスワード.toCharArray(), "scram-sha-256");
    }

    /** 名前の引用を DB に任せて文を作り、実行する。文が返らなければ何もしない。 */
    private void 組み立てて実行する(String 組み立て, String... 名前) throws SQLException {
        try (PreparedStatement 準備 = 接続.prepareStatement(組み立て); Statement 実行 = 接続.createStatement()) {
            for (int 番号 = 0; 番号 < 名前.length; 番号++) {
                準備.setString(番号 + 1, 名前[番号]);
            }
            try (ResultSet 文 = 準備.executeQuery()) {
                if (文.next()) {
                    実行.execute(文.getString(1));
                }
            }
        }
    }
}
