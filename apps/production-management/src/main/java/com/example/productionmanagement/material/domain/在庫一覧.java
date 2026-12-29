package com.example.productionmanagement.material.domain;

import java.math.BigDecimal;
import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/** 資材ごとの在庫の数。 */
@ValueObject
public record 在庫一覧(Map<資材コード, BigDecimal> 値) {

    public 在庫一覧 {
        値 = Map.copyOf(値);
    }

    public BigDecimal 数(資材コード 資材) {
        return 値.getOrDefault(資材, BigDecimal.ZERO);
    }
}
