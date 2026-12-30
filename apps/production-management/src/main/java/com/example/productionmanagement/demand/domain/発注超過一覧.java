package com.example.productionmanagement.demand.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 予測を超えた発注の並び。 */
@ValueObject
public record 発注超過一覧(List<発注超過> 値) {

    public 発注超過一覧 {
        値 = List.copyOf(値);
    }
}
