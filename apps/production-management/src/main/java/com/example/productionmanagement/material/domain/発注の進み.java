package com.example.productionmanagement.material.domain;

import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/** 発注の状態と、これまでに入った量。 */
@ValueObject
public record 発注の進み(発注の状態 状態, BigDecimal 入荷済) {
}
