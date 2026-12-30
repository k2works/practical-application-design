package com.example.productionmanagement.demand.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込めない行の並び。 */
@ValueObject
public record 予測の誤り一覧(List<予測の誤り> 値) {

    public 予測の誤り一覧 {
        値 = List.copyOf(値);
    }
}
