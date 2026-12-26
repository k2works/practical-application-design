package com.example.productionmanagement.inventory.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 先に割り当てる順に並ぶ。 */
@ValueObject
public record 引当の希望一覧(List<引当の希望> 値) {

    public 引当の希望一覧 {
        値 = List.copyOf(値);
    }
}
