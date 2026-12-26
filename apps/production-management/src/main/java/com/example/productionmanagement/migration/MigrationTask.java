package com.example.productionmanagement.migration;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import org.flywaydb.core.Flyway;

/**
 * 移行用タスク（インフラ設計 8.2、10.4）。{@code init} は DB の利用者を用意し、{@code migrate} は表と権限を移行する。
 * 失敗したときは例外で終わり、終了コードが 0 以外になる。
 */
public final class MigrationTask {

    private static final Map<String, 命令> 命令の一覧 = Map.of(
            "init", データベースの利用者::用意する,
            "migrate", MigrationTask::移行する);

    private MigrationTask() {
    }

    public static void main(String[] args) throws SQLException {
        run(System.getenv(), args);
    }

    static void run(Map<String, String> 環境, String... 名前) throws SQLException {
        if (名前.length == 0 || !命令の一覧.keySet().containsAll(List.of(名前))) {
            throw new IllegalArgumentException("命令は init と migrate です");
        }
        接続の設定 設定 = new 接続の設定(環境);
        for (String 一つ : 名前) {
            命令の一覧.get(一つ).実行する(設定);
        }
    }

    private static void 移行する(接続の設定 設定) {
        Flyway.configure()
                .dataSource(設定.値("PRODMGMT_DB_URL"), 設定.値("PRODMGMT_DB_OWNER_USER"),
                        設定.値("PRODMGMT_DB_OWNER_PASSWORD"))
                .locations("classpath:db/migration", "classpath:db/callback")
                .placeholders(Map.of("appUser", 設定.値("PRODMGMT_DB_USER")))
                .load()
                .migrate();
    }

    @FunctionalInterface
    private interface 命令 {
        void 実行する(接続の設定 設定) throws SQLException;
    }
}
