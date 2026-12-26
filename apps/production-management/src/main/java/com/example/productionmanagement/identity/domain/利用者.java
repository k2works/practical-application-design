package com.example.productionmanagement.identity.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 利用者。ログインするアカウント。 */
@AggregateRoot
public record 利用者(
        @Identity ログインID ログインID, 利用者の内容 内容, 保存したパスワード パスワード, 利用者状態 状態, ログインの失敗 失敗, 利用者の版 版) {

    /** 停止された利用者、パスワードが未設定の利用者、ロック中の利用者はログインできない（ログイン許可ポリシー）。 */
    public boolean ログインできる(ロックの決まり 決まり, LocalDateTime 今) {
        return !停止されている() && !パスワード.未設定である() && !失敗.ロック中(決まり, 今);
    }

    public boolean 停止されている() {
        return 状態 == 利用者状態.停止;
    }

    /** ログインに失敗した理由。画面には出さず、監査ログにだけ残す。 */
    public String ログインに失敗した理由(ロックの決まり 決まり, LocalDateTime 今) {
        if (停止されている()) {
            return "停止中";
        }
        if (パスワード.未設定である()) {
            return "パスワードが未設定";
        }
        return 失敗.ロック中(決まり, 今) ? "ロック中" : "パスワードの誤り";
    }

    public boolean パスワードが未設定である() {
        return パスワード.未設定である();
    }

    /** 停止の前や、役割とパスワードの変更の前にログインした端末は、続けて使えない。 */
    public boolean ログインを続けられる(int ログインしたときの版) {
        return !停止されている() && 版.ログイン() == ログインしたときの版;
    }
}
