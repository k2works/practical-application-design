package com.example.productionmanagement.shipping.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注明細ごとの、納品した数の並び。 */
@ValueObject
public record 納品数量一覧(List<納品数量> 値) {

    public 納品数量一覧 {
        値 = List.copyOf(値);
    }

    public int 合計() {
        return 値.stream().mapToInt(納品数量::数).sum();
    }
}
