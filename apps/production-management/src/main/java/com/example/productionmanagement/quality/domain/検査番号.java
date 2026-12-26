package com.example.productionmanagement.quality.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 検査番号。検査した年月ごとに採番する。 */
@ValueObject
public record 検査番号(String 値) {
}
