package com.example.productionmanagement.inventory.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 在庫の整合性の点検の結果（NFR-A-15）。在庫の単位の件数で表す。 */
@ValueObject
public record 在庫の点検(int 数が負, int 引当が超過) {
}
