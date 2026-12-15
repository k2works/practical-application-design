package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.tour.MustSee;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 利用者。ログインするアカウント。
 */
@MustSee(topic = MustSee.題材.認証, description = "ログインできるかの判断。停止された利用者と、パスワードが未設定の利用者は入れない。")
@AggregateRoot
public record 利用者(@Identity ログインID ログインID, パスワードハッシュ ハッシュ, 利用者状態 状態) {

    private static final String 未設定 = "!";

    /** 停止された利用者と、パスワードが未設定の利用者はログインできない。 */
    public boolean ログインできる() {
        return 状態 == 利用者状態.有効 && !未設定.equals(ハッシュ.値());
    }
}
