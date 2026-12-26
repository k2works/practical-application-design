package com.example.productionmanagement.inventory.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 棚卸の進み具合。 */
@ValueObject
public enum 棚卸状態 {
    発行済,
    入力済,
    確定
}
