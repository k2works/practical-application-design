package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売単位。仕様売りは Phase 3 まで使えないため、宣言だけする。
 */
@ValueObject
public enum 販売単位 {
    計量売り("g"),
    個数売り("個"),
    仕様売り("個");

    private final String 表記;

    販売単位(String 単位) {
        this.表記 = 単位;
    }

    public String 単位() {
        return 表記;
    }
}
