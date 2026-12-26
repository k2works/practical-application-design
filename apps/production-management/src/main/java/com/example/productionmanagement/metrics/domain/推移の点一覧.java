package com.example.productionmanagement.metrics.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 推移の点の並び。 */
@ValueObject
public record 推移の点一覧(List<推移の点> 値) {

    public 推移の点一覧 {
        値 = List.copyOf(値);
    }
}
