package com.example.accounting.security.datasource;

import java.time.LocalDateTime;

/**
 * 利用者マスタの行。
 */
public record 利用者の行(
        String ログインID, String パスワードハッシュ, String 利用者状態, Integer 連続失敗回数, LocalDateTime ロック日時,
        String 役割, Boolean 初回設定済) {
}
