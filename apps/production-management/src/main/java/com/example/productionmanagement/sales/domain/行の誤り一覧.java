package com.example.productionmanagement.sales.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込めない行の並び。 */
@ValueObject
public record 行の誤り一覧(List<行の誤り> 値) {

    public 行の誤り一覧 {
        値 = List.copyOf(値);
    }
}
