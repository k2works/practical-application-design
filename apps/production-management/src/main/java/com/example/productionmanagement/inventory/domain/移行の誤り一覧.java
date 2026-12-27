package com.example.productionmanagement.inventory.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 移行在庫の CSV の誤りの並び。 */
@ValueObject
public record 移行の誤り一覧(List<移行の誤り> 値) {

    public 移行の誤り一覧 {
        値 = List.copyOf(値);
    }
}
