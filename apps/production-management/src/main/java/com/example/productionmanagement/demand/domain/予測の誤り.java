package com.example.productionmanagement.demand.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込めない行と、その理由。 */
@ValueObject
public record 予測の誤り(int 行番号, String 理由) {
}
