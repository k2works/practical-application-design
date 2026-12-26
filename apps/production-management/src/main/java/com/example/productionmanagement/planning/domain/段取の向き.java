package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 段取順を、前に動かすか、後ろに動かすか。 */
@ValueObject
public enum 段取の向き {
    前(-1),
    後(1);

    private final int 移動量;

    段取の向き(int 移動量) {
        this.移動量 = 移動量;
    }

    int 差() {
        return 移動量;
    }
}
