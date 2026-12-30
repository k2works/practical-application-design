package com.example.productionmanagement.metrics.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 製作期間の分布の 1 区切り。 */
@ValueObject
public record 日数の帯(String 名前, long 件数) {
}
