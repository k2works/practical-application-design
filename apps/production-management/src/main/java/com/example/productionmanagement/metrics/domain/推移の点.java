package com.example.productionmanagement.metrics.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** ある名前の、ある月の値。月が null の点は、期間をまとめた値。 */
@ValueObject
public record 推移の点(String 名前, LocalDate 月, BigDecimal 値) {
}
