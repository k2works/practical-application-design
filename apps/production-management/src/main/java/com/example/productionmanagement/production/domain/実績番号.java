package com.example.productionmanagement.production.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 実績番号。作業した年月ごとに採番する。 */
@ValueObject
public record 実績番号(String 値) {
}
