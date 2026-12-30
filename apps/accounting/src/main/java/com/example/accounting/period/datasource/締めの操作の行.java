package com.example.accounting.period.datasource;

import java.time.LocalDateTime;

/** 会計期間履歴データの 1 行。 */
public record 締めの操作の行(String 締め操作, String ログインID, LocalDateTime 操作日時, String 理由) {
}
