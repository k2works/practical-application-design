package com.example.productionmanagement.material.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** ある週に、ある資材が要る量。週は月曜の日付で表す。 */
@ValueObject
public record 週の所要(資材コード 資材, LocalDate 週, BigDecimal 量) {
}
