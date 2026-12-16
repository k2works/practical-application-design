package com.example.salesmanagement.security.datasource;

import java.time.LocalDateTime;

/** 監査ログの 1 行。表から読んだままの値。 */
public record 監査記録の行(
        String ログインID, String 操作, String 結果, String テーブル名, String レコードID, LocalDateTime 操作日時, String 備考) {
}
