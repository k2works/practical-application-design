package com.example.productionmanagement.metrics.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注に応えるすべてのロットの工程。ロット番号と工順の順に並ぶ。 */
@ValueObject
public record 工程の状況一覧(List<工程の状況> 値) {

    public 工程の状況一覧 {
        値 = List.copyOf(値);
    }
}
