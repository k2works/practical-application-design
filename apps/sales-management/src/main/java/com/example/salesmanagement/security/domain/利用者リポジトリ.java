package com.example.salesmanagement.security.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 利用者リポジトリ。
 */
@Repository
public interface 利用者リポジトリ {

    Optional<利用者> 利用者を探す(ログインID ログインID);

    ログインIDの一覧 パスワード未設定の利用者();

    /** パスワードが未設定の利用者にだけ残す。 */
    void パスワードのハッシュを残す(ログインID ログインID, パスワードハッシュ ハッシュ);
}
