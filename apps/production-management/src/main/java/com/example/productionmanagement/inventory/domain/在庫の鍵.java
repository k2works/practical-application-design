package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.master.domain.製品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** 在庫を数える単位。置き場所は、いまは製品倉庫の 1 つだけ。 */
@ValueObject
public record 在庫の鍵(製品コード 製品, 在庫のロット ロット) {
}
