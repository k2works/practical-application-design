package com.example.productionmanagement.diemaking.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 状態と、試作の後に決まる項目と、楽観ロックの版。決まっていない項目は null。 */
@ValueObject
public record 案件の進み(案件の状態 状態, 試作の結果 結果, int 版) {

    static 案件の進み 最初() {
        return new 案件の進み(案件の状態.受付, 試作の結果.まだ, 1);
    }

    案件の進み 状態を(案件の状態 次) {
        return new 案件の進み(次, 結果, 版);
    }

    案件の進み 結果を(試作の結果 次) {
        return new 案件の進み(状態, 次, 版);
    }
}
