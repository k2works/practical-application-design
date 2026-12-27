package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.master.domain.製品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** 導入の時点で倉庫にある、1 つの製品の数。 */
@ValueObject
public record 移行在庫(製品コード 製品, int 数) {
}
