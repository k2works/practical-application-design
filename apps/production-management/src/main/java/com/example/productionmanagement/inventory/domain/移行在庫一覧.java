package com.example.productionmanagement.inventory.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 移行する在庫の並び。 */
@ValueObject
public record 移行在庫一覧(List<移行在庫> 値) {

    public 移行在庫一覧 {
        値 = List.copyOf(値);
    }

    public int 合計() {
        return 値.stream().mapToInt(移行在庫::数).sum();
    }
}
