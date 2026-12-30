package com.example.productionmanagement.diemaking.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 金型製作案件の状態。 */
@ValueObject
public enum 案件の状態 {
    受付,
    仕様確認中,
    設計中,
    製作中,
    試作確認中,
    完了,
    中止;

    boolean 進行中() {
        return this != 完了 && this != 中止;
    }

    /** 仕様が決まった後で、試作が終わる前。 */
    boolean 作業中() {
        return this == 設計中 || this == 製作中 || this == 試作確認中;
    }
}
