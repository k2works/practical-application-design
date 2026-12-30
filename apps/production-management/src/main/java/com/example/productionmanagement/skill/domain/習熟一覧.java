package com.example.productionmanagement.skill.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 担当者ごとのレベルの一覧。 */
@ValueObject
public record 習熟一覧(List<習熟> 値) {

    public 習熟一覧 {
        値 = List.copyOf(値);
    }

    public long 単独以上の人数() {
        return 値.stream().filter(習熟 -> 習熟.レベル().単独以上()).count();
    }
}
