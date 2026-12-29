package com.example.productionmanagement.material.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 資材の発注の状態。 */
@ValueObject
public enum 発注の状態 {
    発注済,
    一部入荷,
    入荷完了,
    取消;

    public boolean 取り消せる() {
        return this == 発注済;
    }

    public boolean 入荷を待つ() {
        return this == 発注済 || this == 一部入荷;
    }
}
