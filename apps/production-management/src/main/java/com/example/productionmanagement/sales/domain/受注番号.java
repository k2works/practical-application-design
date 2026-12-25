package com.example.productionmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 受注番号。受注日の年月ごとに採番する。 */
@ValueObject
public record 受注番号(String 値) {
}
