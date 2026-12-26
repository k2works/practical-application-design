package com.example.productionmanagement.metrics.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 遅れたロットに応える受注明細の並び。 */
@ValueObject
public record 影響する受注明細一覧(List<影響する受注明細> 値) {

    public 影響する受注明細一覧 {
        値 = List.copyOf(値);
    }
}
