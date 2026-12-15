package com.example.salesmanagement.security.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 利用者リポジトリ。
 */
@Repository
public interface 利用者リポジトリ {

    Optional<利用者> 利用者を探す(ログインID ログインID);

    /** 失敗の回数を数え漏らさないように、利用者の行を排他して読む。 */
    Optional<ログインの失敗> ログインの失敗を排他して読む(ログインID ログインID);

    void ログインの失敗を残す(ログインID ログインID, ログインの失敗 失敗);

    ログインIDの一覧 パスワード未設定の利用者();

    /** 利用者が決めたパスワードを残し、初回設定を済みにする。 */
    void パスワードを決めて残す(ログインID ログインID, パスワードハッシュ ハッシュ);

    /** パスワードが未設定の利用者にだけ残す。 */
    void パスワードのハッシュを残す(ログインID ログインID, パスワードハッシュ ハッシュ);
}
