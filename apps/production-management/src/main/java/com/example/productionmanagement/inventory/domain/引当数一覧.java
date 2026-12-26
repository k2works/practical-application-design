package com.example.productionmanagement.inventory.domain;

import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注明細ごとの、引き当てて、まだ出荷していない数。 */
@ValueObject
public record 引当数一覧(Map<引当先, Integer> 値) {

    public 引当数一覧 {
        値 = Map.copyOf(値);
    }

    /** 引当のない明細は 0。 */
    public int 数(引当先 先) {
        return 値.getOrDefault(先, 0);
    }
}
