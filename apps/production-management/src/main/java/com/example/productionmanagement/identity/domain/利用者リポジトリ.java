package com.example.productionmanagement.identity.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 利用者リポジトリ。 */
@Repository
public interface 利用者リポジトリ {

    Optional<利用者> 利用者を探す(ログインID ログインID);

    /** パスワードが未設定の利用者にだけ残す。設定済みなら何もしない。 */
    void 初期パスワードを残す(ログインID ログインID, パスワードハッシュ ハッシュ);
}
