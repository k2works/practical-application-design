package com.example.productionmanagement.material.domain;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 生産の残りから求めた、資材の週ごとの所要。 */
@ValueObject
public record 所要一覧(List<週の所要> 値) {

    public 所要一覧 {
        値 = List.copyOf(値);
    }

    /** 在庫と、その週までに入る発注残を引いても足りない量を、週の順に求める。 */
    public 過不足一覧 過不足(資材コード 資材, BigDecimal 在庫, 発注残一覧 発注残) {
        List<週の所要> 週の順 = 値.stream().filter(所要 -> 所要.資材().equals(資材))
                .sorted(Comparator.comparing(週の所要::週)).toList();
        return new 過不足一覧(IntStream.range(0, 週の順.size()).mapToObj(位置 -> {
            週の所要 所要 = 週の順.get(位置);
            BigDecimal 累計 = 週の順.stream().limit(位置 + 1L).map(週の所要::量).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal 不足 = 累計.subtract(在庫).subtract(発注残.この週までの量(資材, 所要.週())).max(BigDecimal.ZERO);
            return new 週の過不足(所要.週(), 所要.量(), 発注残.この週の量(資材, 所要.週()), 不足);
        }).toList());
    }
}
