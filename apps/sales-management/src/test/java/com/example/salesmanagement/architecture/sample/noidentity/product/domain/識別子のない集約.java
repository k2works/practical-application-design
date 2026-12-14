package com.example.salesmanagement.architecture.sample.noidentity.product.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;

/** 違反の見本: 集約ルートなのに識別子がない。 */
@AggregateRoot
public record 識別子のない集約(String 値) {
}
