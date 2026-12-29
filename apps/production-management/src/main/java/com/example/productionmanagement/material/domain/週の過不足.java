package com.example.productionmanagement.material.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** ある週の、資材の要る量と入る量と足りない量。足りない量は、前の週からの積み上げで数える。 */
@ValueObject
public record 週の過不足(LocalDate 週, BigDecimal 所要, BigDecimal 入る量, BigDecimal 不足) {
}
