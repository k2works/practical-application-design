package com.example.salesmanagement.security.datasource;

/**
 * 利用者マスタの行。
 */
public record 利用者の行(String ログインID, String パスワードハッシュ, String 利用者状態) {
}
