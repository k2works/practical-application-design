package com.example.productionmanagement.inventory.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 引き当てたきっかけ。名前は、DB の区分と同じにする。 */
@ValueObject
public enum 引当契機 {
    手動,
    検査時自動
}
