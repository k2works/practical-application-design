package com.example.salesmanagement.security.domain;

/**
 * 利用者。ログインするアカウント。
 */
public record 利用者(ログインID ログインID, パスワードハッシュ ハッシュ, 利用者状態 状態) {

    private static final String 未設定 = "!";

    /** 停止された利用者と、パスワードが未設定の利用者はログインできない。 */
    public boolean ログインできる() {
        return 状態 == 利用者状態.有効 && !未設定.equals(ハッシュ.値());
    }
}
