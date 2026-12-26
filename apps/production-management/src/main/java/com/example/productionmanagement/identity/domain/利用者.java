package com.example.productionmanagement.identity.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 利用者。ログインするアカウント。 */
@AggregateRoot
public record 利用者(
        @Identity ログインID ログインID, String 利用者名, パスワードハッシュ ハッシュ, 利用者状態 状態, 役割の集まり 役割, ログインの失敗 失敗,
        boolean 仮パスワード, boolean 共用端末) {

    /** 停止された利用者、パスワードが未設定の利用者、ロック中の利用者はログインできない（ログイン許可ポリシー）。 */
    public boolean ログインできる(ロックの決まり 決まり, LocalDateTime 今) {
        return !停止されている() && !パスワードが未設定である() && !失敗.ロック中(決まり, 今);
    }

    public boolean 停止されている() {
        return 状態 == 利用者状態.停止;
    }

    /** ログインに失敗した理由。画面には出さず、監査ログにだけ残す。 */
    public String ログインに失敗した理由(ロックの決まり 決まり, LocalDateTime 今) {
        if (停止されている()) {
            return "停止中";
        }
        if (パスワードが未設定である()) {
            return "パスワードが未設定";
        }
        return 失敗.ロック中(決まり, 今) ? "ロック中" : "パスワードの誤り";
    }

    public boolean パスワードが未設定である() {
        return パスワードハッシュ.未設定.equals(ハッシュ);
    }
}
