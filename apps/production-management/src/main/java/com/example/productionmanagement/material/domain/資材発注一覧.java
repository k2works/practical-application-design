package com.example.productionmanagement.material.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 新しい順の資材の発注。 */
@ValueObject
public record 資材発注一覧(List<資材発注> 値) {

    public 資材発注一覧 {
        値 = List.copyOf(値);
    }

    public Optional<資材発注> 探す(発注番号 番号) {
        return 値.stream().filter(発注 -> 発注.番号().equals(番号)).findFirst();
    }
}
