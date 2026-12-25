package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 利用者。ログインするアカウント。 */
@AggregateRoot
public record 利用者(@Identity ログインID ログインID, String 利用者名, パスワードハッシュ ハッシュ, 利用者状態 状態, 役割の集まり 役割) {

    /** 停止された利用者と、パスワードが未設定の利用者はログインできない（ログイン許可ポリシー）。 */
    public boolean ログインできる() {
        return !停止されている() && !パスワードが未設定である();
    }

    public boolean 停止されている() {
        return 状態 == 利用者状態.停止;
    }

    /** ログインに失敗した理由。画面には出さず、監査ログにだけ残す。 */
    public String ログインに失敗した理由() {
        if (停止されている()) {
            return "停止中";
        }
        return パスワードが未設定である() ? "パスワードが未設定" : "パスワードの誤り";
    }

    public boolean パスワードが未設定である() {
        return パスワードハッシュ.未設定.equals(ハッシュ);
    }
}
