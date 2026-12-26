package com.example.accounting.testsupport;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;

/** 移行の初期データにいない役割の利用者を足し、使い終わったら消す。 */
public final class 役割の見本 {

    private 役割の見本() {
    }

    public static void 足す(JdbcTemplate jdbcTemplate) {
        List.of("社長", "税理士", "企画・開発担当者").forEach(役割 -> jdbcTemplate.update("""
                INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "役割", "パスワードハッシュ", "利用者状態",
                                          "初回設定済", "作成者", "更新者")
                VALUES (?, ?, ?, '!', '有効', TRUE, 'mihon', 'mihon')""", 役割, 役割, 役割));
    }

    public static void 消す(JdbcTemplate jdbcTemplate) {
        記録の初期化.戻す(jdbcTemplate);
        jdbcTemplate.update("DELETE FROM \"利用者マスタ\" WHERE \"作成者\" = 'mihon'");
    }
}
