package com.example.accounting.security.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 利用の状態。
 */
@ValueObject
public record 利用の状態(利用者状態 状態, boolean 初回設定済) {

    public static 利用の状態 使える() {
        return new 利用の状態(利用者状態.有効, true);
    }

    /** 仮のパスワードのままで、自分のパスワードを決めていない。 */
    public static 利用の状態 仮の() {
        return new 利用の状態(利用者状態.有効, false);
    }

    public static 利用の状態 停止した() {
        return new 利用の状態(利用者状態.停止, true);
    }

    public boolean 有効である() {
        return 状態 == 利用者状態.有効;
    }

    public boolean 操作できる() {
        return 有効である() && 初回設定済;
    }
}
