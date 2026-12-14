package com.example.salesmanagement.shared;

import java.math.RoundingMode;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 円未満の丸め方。
 */
@ValueObject
public enum 円未満の丸め方 {
    切り捨て(RoundingMode.DOWN),
    切り上げ(RoundingMode.UP),
    四捨五入(RoundingMode.HALF_UP);

    private final RoundingMode 端数の扱い;

    円未満の丸め方(RoundingMode 方式) {
        this.端数の扱い = 方式;
    }

    public RoundingMode 方式() {
        return 端数の扱い;
    }
}
