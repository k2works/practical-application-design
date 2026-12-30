package com.example.productionmanagement.skill.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 実施日の順の、取り消していない実績。 */
@ValueObject
public record OJT実績一覧(List<OJT実績> 値) {

    public OJT実績一覧 {
        値 = List.copyOf(値);
    }
}
