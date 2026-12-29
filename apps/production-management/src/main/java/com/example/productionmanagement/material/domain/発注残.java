package com.example.productionmanagement.material.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** まだ入っていない資材の量と、入る予定の日。 */
@ValueObject
public record 発注残(資材コード 資材, LocalDate 納期, BigDecimal 量) {

    boolean この週までに入る(資材コード 対象, LocalDate 週) {
        return 資材.equals(対象) && 納期.isBefore(週.plusWeeks(1));
    }

    boolean この週に入る(資材コード 対象, LocalDate 週) {
        return この週までに入る(対象, 週) && !納期.isBefore(週);
    }
}
