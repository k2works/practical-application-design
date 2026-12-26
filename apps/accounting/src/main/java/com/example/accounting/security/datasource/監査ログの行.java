package com.example.accounting.security.datasource;

import java.time.LocalDateTime;

/**
 * 監査ログに足す行。
 */
record 監査ログの行(
        String loginId, String operation, String table, String key, Integer changeId, LocalDateTime at,
        String result, String note) {
}
