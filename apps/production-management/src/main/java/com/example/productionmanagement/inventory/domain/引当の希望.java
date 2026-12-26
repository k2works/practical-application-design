package com.example.productionmanagement.inventory.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 受注明細が求める数。 */
@ValueObject
public record 引当の希望(引当先 先, int 数) {
}
