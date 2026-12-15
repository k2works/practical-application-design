package com.example.salesmanagement.security.presentation;

import org.springframework.jdbc.core.JdbcTemplate;

/** テストで使う利用者を、社員と役割と一緒に用意する。 */
public final class 利用者の準備 {

    private 利用者の準備() {
    }

    public static void 用意する(JdbcTemplate jdbc, String loginId, String 状態, String... 役割一覧) {
        Integer 件数 = jdbc.queryForObject(
                "SELECT count(*) FROM \"利用者マスタ\" WHERE \"ログインID\" = ?", Integer.class, loginId);
        if (件数 != null && 件数 > 0) {
            return;
        }
        String 社員コード = "T" + Integer.toHexString(loginId.hashCode());
        社員コード = 社員コード.substring(0, Math.min(10, 社員コード.length()));
        jdbc.update("INSERT INTO \"社員マスタ\" (\"社員コード\", \"社員名\", \"部門コード\", \"開始日\", \"作成者\", \"更新者\")"
                + " VALUES (?, ?, '121000', DATE '2027-01-01', 'test', 'test')", 社員コード, loginId);
        jdbc.update("INSERT INTO \"利用者マスタ\" (\"ログインID\", \"社員コード\", \"パスワードハッシュ\", \"利用者状態\","
                + " \"初回設定済\", \"作成者\", \"更新者\") VALUES (?, ?, '{noop}x', ?, TRUE, 'test', 'test')",
                loginId, 社員コード, 状態);
        for (String 役割 : 役割一覧) {
            jdbc.update("INSERT INTO \"利用者役割\" (\"利用者ID\", \"役割\", \"作成者\", \"更新者\")"
                    + " SELECT \"利用者ID\", ?, 'test', 'test' FROM \"利用者マスタ\" WHERE \"ログインID\" = ?", 役割, loginId);
        }
    }
}
