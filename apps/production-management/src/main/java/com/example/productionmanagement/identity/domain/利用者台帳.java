package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 管理者が利用者を登録し、変えるためのリポジトリ。操作した人は、保存するときに残す。 */
@Repository
public interface 利用者台帳 {

    利用者一覧 すべての利用者();

    部門一覧 すべての部門();

    /** 利用者の変更を 1 つずつ行うために、前の変更が終わるのを待つ。取引が終わるまで、次の変更を待たせる。 */
    void 順番を待つ();

    int 有効な管理者の数();

    /** 同じログイン ID があれば、何もせず false を返す。 */
    boolean 登録する(ログインID ログインID, 利用者の内容 内容, パスワードハッシュ 渡す値);

    void 内容を残す(ログインID ログインID, 利用者の内容 内容);

    void 状態を残す(ログインID ログインID, 利用者状態 状態);

    void ロックを解く(ログインID ログインID);

    /** 仮のパスワードにする。ロックも解く。 */
    void パスワードを渡し直す(ログインID ログインID, パスワードハッシュ 渡す値);

    /** ログイン中の端末を、次の操作で使えなくする。 */
    void ログインを切る(ログインID ログインID);
}
