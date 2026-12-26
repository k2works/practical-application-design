package com.example.productionmanagement.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの顧客の、顧客側製品コード順の対応。 */
@ValueObject
public record 製品の対応一覧(List<製品の対応> 値) {

    public 製品の対応一覧 {
        値 = List.copyOf(値);
    }
}
