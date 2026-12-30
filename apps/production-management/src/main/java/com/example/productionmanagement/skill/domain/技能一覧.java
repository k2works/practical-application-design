package com.example.productionmanagement.skill.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 承継したい技能の一覧。 */
@ValueObject
public record 技能一覧(List<技能> 値) {

    public 技能一覧 {
        値 = List.copyOf(値);
    }

    public Optional<技能> 探す(技能番号 番号) {
        return 値.stream().filter(技能 -> 技能.番号().equals(番号)).findFirst();
    }
}
