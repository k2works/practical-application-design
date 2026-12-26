package com.example.productionmanagement.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込めない行の並び。 */
@ValueObject
public record 製品の取込の誤り一覧(List<製品の取込の誤り> 値) {

    public 製品の取込の誤り一覧 {
        値 = List.copyOf(値);
    }
}
