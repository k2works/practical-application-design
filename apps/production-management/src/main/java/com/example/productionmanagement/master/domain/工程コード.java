package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 工程コード。 */
@ValueObject
public record 工程コード(String 値) {

    private static final String プレス加工 = "PRESS";

    /** 金型を替える段取があり、その時間を記録する工程。 */
    public boolean 段取時間を記録する() {
        return プレス加工.equals(値);
    }
}
