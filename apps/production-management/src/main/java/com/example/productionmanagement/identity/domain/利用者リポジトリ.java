package com.example.productionmanagement.identity.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 利用者リポジトリ。 */
@Repository
public interface 利用者リポジトリ {

    Optional<利用者> 利用者を探す(ログインID ログインID);

    /** 同時の変更を待たせてから読む。 */
    Optional<利用者> 押さえて探す(ログインID ログインID);

    void 失敗を残す(ログインID ログインID, ログインの失敗 失敗);

    /** パスワードが未設定の利用者にだけ残す。設定済みなら何もしない。 */
    void 初期パスワードを残す(ログインID ログインID, パスワードハッシュ ハッシュ, boolean 仮である);

    /** 本人が設定したパスワードを残す。仮のパスワードではなくなる。 */
    void パスワードを残す(ログインID ログインID, パスワードハッシュ ハッシュ);
}
