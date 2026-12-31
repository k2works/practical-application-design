package com.example.accounting.security.datasource;

import java.time.LocalDateTime;

/** 監査ログの検索の SQL に渡す指定。指定のない項目は null。 */
record 監査の検索の指定(LocalDateTime from, LocalDateTime before, String loginId, String operation, String table,
        String keyPattern) {
}
