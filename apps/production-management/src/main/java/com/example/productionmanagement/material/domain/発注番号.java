package com.example.productionmanagement.material.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 資材の発注番号。 */
@ValueObject
public record 発注番号(String 値) {
}
