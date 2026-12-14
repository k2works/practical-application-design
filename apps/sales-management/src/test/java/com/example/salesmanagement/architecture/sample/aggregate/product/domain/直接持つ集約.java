package com.example.salesmanagement.architecture.sample.aggregate.product.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 違反の見本: 別の集約を、識別子ではなく直接持つ。 */
@AggregateRoot
public record 直接持つ集約(@Identity String 番号, 相手の集約 相手) {
}
