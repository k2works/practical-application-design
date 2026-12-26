package com.example.productionmanagement.metrics.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 絞り込みで選ぶ、コードと名前の組。 */
@ValueObject
public record 絞り込みの候補(String コード, String 名称) {
}
