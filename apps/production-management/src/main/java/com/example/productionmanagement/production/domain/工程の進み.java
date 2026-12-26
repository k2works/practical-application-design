package com.example.productionmanagement.production.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 工程を、いま始められるか。 */
@ValueObject
public enum 工程の進み {
    前工程未完了,
    着手できる,
    仕掛,
    完了,
    一部完了,
    続行中,
    手直し中;

    /** 完了の登録を受け付けられる。 */
    public boolean 完了を登録できる() {
        return this == 着手できる || this == 仕掛 || this == 続行中 || this == 手直し中;
    }

    /** 完了が登録されている。 */
    public boolean 終わった() {
        return this == 完了 || this == 一部完了;
    }
}
