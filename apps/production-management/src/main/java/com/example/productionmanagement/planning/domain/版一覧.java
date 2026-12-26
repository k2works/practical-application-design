package com.example.productionmanagement.planning.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの対象週の、計画の版。古い順に並ぶ。 */
@ValueObject
public record 版一覧(List<計画の版> 値) {

    public 版一覧 {
        値 = List.copyOf(値);
    }

    public Optional<計画の版> 最新() {
        return 値.isEmpty() ? Optional.empty() : Optional.of(値.getLast());
    }
}
