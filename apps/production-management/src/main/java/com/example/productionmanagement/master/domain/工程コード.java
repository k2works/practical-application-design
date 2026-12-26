package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 工程コード。 */
@ValueObject
public record 工程コード(String 値) {

    private static final String プレス加工 = "PRESS";
    private static final String 板金加工 = "SHEET";

    /** 金型を替えて使う工程。使用金型と標準段取時間を決められる。 */
    public boolean 金型を使う() {
        return プレス加工.equals(値);
    }

    boolean 板金加工である() {
        return 板金加工.equals(値);
    }
}
