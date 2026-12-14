package com.example.salesmanagement.architecture.sample.aggregate.product.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 見本: 参照される集約。 */
@AggregateRoot
public record 相手の集約(@Identity String 番号) {
}
