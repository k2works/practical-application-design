package com.example.productionmanagement.production.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 日の生産指示。設備ごとに、段取順に並ぶ。 */
@ValueObject
public record 生産指示一覧(List<生産指示> 値) {

    public 生産指示一覧 {
        値 = List.copyOf(値);
    }
}
