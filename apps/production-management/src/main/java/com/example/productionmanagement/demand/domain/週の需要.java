package com.example.productionmanagement.demand.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 週間の需要の数。週は月曜で表す。 */
@ValueObject
public record 週の需要(LocalDate 週, int 数量) {
}
