package com.example.productionmanagement.demand.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 月の需要を割り振った、週の順の需要。 */
@ValueObject
public record 週の需要一覧(List<週の需要> 値) {

    public 週の需要一覧 {
        値 = List.copyOf(値);
    }
}
