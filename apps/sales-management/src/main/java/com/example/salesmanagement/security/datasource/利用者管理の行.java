package com.example.salesmanagement.security.datasource;

/**
 * 利用者の管理の画面で見る行。
 */
public record 利用者管理の行(String ログインID, String 社員名, String 部門コード, String 部門名, String 利用者状態) {
}
