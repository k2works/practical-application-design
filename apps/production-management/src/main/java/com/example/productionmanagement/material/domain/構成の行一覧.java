package com.example.productionmanagement.material.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 資材構成の行。工程の順に並ぶ。 */
@ValueObject
public record 構成の行一覧(List<構成の行> 値) {

    public 構成の行一覧 {
        値 = List.copyOf(値);
    }

    boolean 同じ工程と資材がある(構成の行 行) {
        return 値.stream().anyMatch(行::同じ工程と資材);
    }
}
