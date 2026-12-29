package com.example.productionmanagement.metrics.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 納期を過ぎた未納品の明細の並び。納期の古い順。 */
@ValueObject
public record 未納品の明細一覧(List<未納品の明細> 値) {

    public 未納品の明細一覧 {
        値 = List.copyOf(値);
    }
}
