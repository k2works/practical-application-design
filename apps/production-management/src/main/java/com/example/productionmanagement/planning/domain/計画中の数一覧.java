package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注明細ごとの、完成していないロットで作っている数。 */
@ValueObject
public record 計画中の数一覧(Map<受注明細番号, Integer> 値) {

    public 計画中の数一覧 {
        値 = Map.copyOf(値);
    }

    /** ロットで作っていない明細は 0。 */
    public int 数(受注明細番号 番号) {
        return 値.getOrDefault(番号, 0);
    }
}
