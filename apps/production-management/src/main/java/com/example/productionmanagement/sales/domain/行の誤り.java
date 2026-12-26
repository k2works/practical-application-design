package com.example.productionmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込めない行と、その理由。 */
@ValueObject
public record 行の誤り(int 行番号, String 内容, String 理由) {
}
