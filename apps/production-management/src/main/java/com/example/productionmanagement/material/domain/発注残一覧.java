package com.example.productionmanagement.material.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 入る予定の資材。 */
@ValueObject
public record 発注残一覧(List<発注残> 値) {

    public 発注残一覧 {
        値 = List.copyOf(値);
    }

    BigDecimal この週までの量(資材コード 資材, LocalDate 週) {
        return 値.stream().filter(残 -> 残.この週までに入る(資材, 週)).map(発注残::量)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    BigDecimal この週の量(資材コード 資材, LocalDate 週) {
        return 値.stream().filter(残 -> 残.この週に入る(資材, 週)).map(発注残::量)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal 合計(資材コード 資材) {
        return 値.stream().filter(残 -> 残.資材().equals(資材)).map(発注残::量).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
