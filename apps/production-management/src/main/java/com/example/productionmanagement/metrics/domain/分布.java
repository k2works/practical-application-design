package com.example.productionmanagement.metrics.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 30 日ごとの件数。 */
@ValueObject
public record 分布(List<日数の帯> 帯) {

    public 分布 {
        帯 = List.copyOf(帯);
    }
}
