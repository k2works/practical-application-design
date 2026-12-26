package com.example.productionmanagement.metrics.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 絞り込みの候補。使わなくなったものも、過去の受注を探すために含める。 */
@ValueObject
public record 絞り込みの候補一覧(List<絞り込みの候補> 値) {

    public 絞り込みの候補一覧 {
        値 = List.copyOf(値);
    }
}
