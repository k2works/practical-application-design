package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 前の版と違う工程。追加では前、削除では後が null。 */
@ValueObject
public record 計画差分の行(差分区分 区分, 計画行 前, 計画行 後) {

    /** 違いがある行の、ロットと工順を持つ方。 */
    public 計画行 対象() {
        return 後 == null ? 前 : 後;
    }
}
