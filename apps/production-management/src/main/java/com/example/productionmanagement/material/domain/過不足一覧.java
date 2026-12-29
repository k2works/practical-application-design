package com.example.productionmanagement.material.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 資材 1 つ分の、週の順の過不足。 */
@ValueObject
public record 過不足一覧(List<週の過不足> 値) {

    public 過不足一覧 {
        値 = List.copyOf(値);
    }
}
