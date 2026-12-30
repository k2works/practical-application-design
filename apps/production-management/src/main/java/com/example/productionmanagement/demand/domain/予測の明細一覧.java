package com.example.productionmanagement.demand.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 検証を通った予測の明細の並び。 */
@ValueObject
public record 予測の明細一覧(List<予測の明細> 値) {

    public 予測の明細一覧 {
        値 = List.copyOf(値);
    }
}
