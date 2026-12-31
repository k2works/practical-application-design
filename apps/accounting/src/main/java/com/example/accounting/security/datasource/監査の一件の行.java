package com.example.accounting.security.datasource;

import java.time.LocalDateTime;

/** 監査ログの 1 件と、変更の前後の JSON の文字列。 */
public record 監査の一件の行(int id, LocalDateTime at, String loginId, String operation, String result, String table,
        String key, String note, String before, String after) {
}
