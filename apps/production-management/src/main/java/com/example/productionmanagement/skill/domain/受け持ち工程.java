package com.example.productionmanagement.skill.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 金型製作の案件で受け持つ工程。結び付けないときは空。 */
@ValueObject
public record 受け持ち工程(String 値) {

    public boolean 指定なし() {
        return 値.isEmpty();
    }
}
