package com.example.accounting.security.domain;

import com.example.accounting.shared.操作;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 利用者。ログインするアカウント。
 */
@AggregateRoot
public record 利用者(@Identity ログインID ログインID, パスワードハッシュ ハッシュ, 利用者状態 状態,
                  ログインの失敗 失敗, 役割 役割) {

    private static final String 未設定 = "!";

    /** 停止された利用者には、どの操作も許さない。 */
    public boolean 許す(操作 操作) {
        return 状態 == 利用者状態.有効 && 役割.許す(操作);
    }

    /** 停止された利用者、パスワードが未設定の利用者、ロックされている利用者はログインできない。 */
    public boolean ログインできる(LocalDateTime 日時, ロックの規則 規則) {
        return 失敗の理由(日時, 規則) == ログイン失敗の理由.パスワードの誤り;
    }

    /** ログインに失敗したときの理由。ログインできる利用者なら、パスワードの誤りになる。 */
    public ログイン失敗の理由 失敗の理由(LocalDateTime 日時, ロックの規則 規則) {
        if (状態 != 利用者状態.有効) {
            return ログイン失敗の理由.停止中;
        }
        if (未設定.equals(ハッシュ.値())) {
            return ログイン失敗の理由.パスワード未設定;
        }
        return 失敗.ロックされている(日時, 規則) ? ログイン失敗の理由.ロック中 : ログイン失敗の理由.パスワードの誤り;
    }
}
