package com.example.productionmanagement.metrics.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 月の順に並んだ値。 */
@ValueObject
public record 推移の値一覧(List<推移の値> 値) {

    public 推移の値一覧 {
        値 = List.copyOf(値);
    }
}
