package com.example.productionmanagement.inventory.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの受注明細に引き当てた順の、引当の残り。 */
@ValueObject
public record 引当の残り一覧(List<引当の残り> 値) {

    public 引当の残り一覧 {
        値 = List.copyOf(値);
    }
}
