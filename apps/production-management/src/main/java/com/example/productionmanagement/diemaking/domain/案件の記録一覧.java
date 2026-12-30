package com.example.productionmanagement.diemaking.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 記録した順の記録。 */
@ValueObject
public record 案件の記録一覧(List<案件の記録> 値) {

    public 案件の記録一覧 {
        値 = List.copyOf(値);
    }
}
