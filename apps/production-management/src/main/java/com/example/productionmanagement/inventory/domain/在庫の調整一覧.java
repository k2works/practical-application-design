package com.example.productionmanagement.inventory.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 差異を、在庫の単位に割り付けた結果。 */
@ValueObject
public record 在庫の調整一覧(List<在庫の調整> 値) {

    public 在庫の調整一覧 {
        値 = List.copyOf(値);
    }
}
