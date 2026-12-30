package com.example.productionmanagement.quality.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 不良の傾向の一覧。 */
@ValueObject
public record 不良の傾向一覧(List<不良の傾向> 値) {

    public 不良の傾向一覧 {
        値 = List.copyOf(値);
    }
}
