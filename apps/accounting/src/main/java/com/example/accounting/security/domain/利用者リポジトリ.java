package com.example.accounting.security.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 利用者リポジトリ。
 */
@Repository
public interface 利用者リポジトリ {

    Optional<利用者> 利用者を探す(ログインID ログインID);

    /** 失敗の回数を数え落とさないように、変え終わるまで、ほかの処理を待たせる。 */
    Optional<利用者> 変えるために探す(ログインID ログインID);

    void ログインの失敗を残す(ログインID ログインID, ログインの失敗 失敗);

    ログインIDの一覧 パスワード未設定の利用者();

    /** パスワードが未設定の利用者にだけ残す。 */
    void 初期パスワードを残す(ログインID ログインID, パスワードハッシュ ハッシュ, boolean 初回の変更を求める);
}
