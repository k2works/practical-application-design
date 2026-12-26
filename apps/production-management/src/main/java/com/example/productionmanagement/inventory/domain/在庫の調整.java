package com.example.productionmanagement.inventory.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの在庫の単位に足す数。減らすときは負。 */
@ValueObject
public record 在庫の調整(在庫の鍵 鍵, int 数) {
}
