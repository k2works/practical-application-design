package com.example.productionmanagement.inventory.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 在庫になったロットの番号。在庫は、ロットの中身を知らない。 */
@ValueObject
public record 在庫のロット(String 値) {
}
