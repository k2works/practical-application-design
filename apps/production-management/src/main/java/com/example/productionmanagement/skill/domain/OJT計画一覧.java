package com.example.productionmanagement.skill.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取り消していない OJT の計画。 */
@ValueObject
public record OJT計画一覧(List<OJT計画> 値) {

    public OJT計画一覧 {
        値 = List.copyOf(値);
    }

    public Optional<OJT計画> 探す(OJT番号 番号) {
        return 値.stream().filter(計画 -> 計画.番号().equals(番号)).findFirst();
    }
}
