package com.example.accounting.security.domain;

/**
 * 利用者リポジトリ。
 */
public interface 利用者リポジトリ {

    ログインIDの一覧 パスワード未設定の利用者();

    /** パスワードが未設定の利用者にだけ残す。 */
    void パスワードのハッシュを残す(ログインID ログインID, パスワードハッシュ ハッシュ);
}
