package com.example.salesmanagement.stock.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 引当候補の並び。 */
@ValueObject
public record 引当候補の一覧(List<引当候補> 候補) {

    public 引当候補の一覧 {
        候補 = List.copyOf(候補);
    }
}
