package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 利用者。ログインするアカウント。
 */
@MustSee(topic = MustSee.題材.認証, description = "ログインできるかの判断。停止された利用者と、パスワードが未設定の利用者は入れない。")
@AggregateRoot
public record 利用者(@Identity ログインID ログインID, パスワードハッシュ ハッシュ, 利用者状態 状態, 役割の集まり 役割,
        ログインの失敗 失敗, boolean 初回設定済) {

    private static final String 未設定 = "!";

    public boolean 有効() {
        return 状態 == 利用者状態.有効;
    }

    /** 停止された利用者と、パスワードが未設定の利用者はログインできない。 */
    public boolean ログインできる() {
        return 有効() && !未設定.equals(ハッシュ.値());
    }

    /** 業務の操作は、初回のパスワードを設定してから行う。 */
    public boolean 業務を始められる() {
        return 有効() && 初回設定済;
    }

    public boolean ロックされている(LocalDateTime 日時, ロックの規則 規則) {
        return 失敗.ロックされている(日時, 規則);
    }
}
