package com.example.productionmanagement.inventory.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 移行在庫の CSV の、誤りのある行と理由。 */
@ValueObject
public record 移行の誤り(int 行番号, String 理由) {
}
