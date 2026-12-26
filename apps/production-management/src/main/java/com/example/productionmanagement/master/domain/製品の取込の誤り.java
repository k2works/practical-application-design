package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込めない行と、その理由。 */
@ValueObject
public record 製品の取込の誤り(int 行番号, String 理由) {
}
