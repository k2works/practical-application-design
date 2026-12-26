package com.example.accounting.testsupport;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;

/** 監査ログを、残った順に「ログイン ID/操作/結果/対象の表/対象のキー/変更の種類」で読む。 */
public final class 監査の読み取り {

    private 監査の読み取り() {
    }

    public static List<String> すべて(JdbcTemplate jdbcTemplate) {
        return jdbcTemplate.queryForList("""
                SELECT CONCAT_WS('/', a."ログインID", a."操作", a."結果", a."対象テーブル", a."対象キー", c."操作種別")
                FROM "監査ログデータ" a LEFT JOIN "変更ログ" c ON c."ログID" = a."変更ログID"
                ORDER BY a."ID\"""", String.class);
    }
}
