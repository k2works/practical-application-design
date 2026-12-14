package com.example.salesmanagement.security.domain;

import java.util.Optional;

/**
 * 利用者リポジトリ。
 */
public interface 利用者リポジトリ {

    Optional<利用者> 利用者を探す(ログインID ログインID);

    ログインIDの一覧 パスワード未設定の利用者();

    /** パスワードが未設定の利用者にだけ残す。 */
    void パスワードのハッシュを残す(ログインID ログインID, パスワードハッシュ ハッシュ);
}
