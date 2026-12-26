package com.example.productionmanagement.metrics.domain;

import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの月の値。記録のない月は null。 */
@ValueObject
public record 推移の値(BigDecimal 値) {
}
