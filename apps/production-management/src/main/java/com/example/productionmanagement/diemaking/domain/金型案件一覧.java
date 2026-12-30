package com.example.productionmanagement.diemaking.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受領日の新しい順の案件。 */
@ValueObject
public record 金型案件一覧(List<金型案件> 値) {

    public 金型案件一覧 {
        値 = List.copyOf(値);
    }
}
