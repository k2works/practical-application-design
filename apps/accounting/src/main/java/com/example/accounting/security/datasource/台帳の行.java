package com.example.accounting.security.datasource;

/**
 * 利用者の台帳の 1 行。
 */
public record 台帳の行(
        String ログインID, String 利用者名, String 連絡先, String 役割, String 利用者状態, Boolean 初回設定済) {
}
