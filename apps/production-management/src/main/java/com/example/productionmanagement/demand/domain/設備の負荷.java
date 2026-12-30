package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.設備コード;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの設備の、1 週間の負荷（日）。能力は、週 5 日（1 日 8 時間）。 */
@ValueObject
public record 設備の負荷(設備コード 設備, LocalDate 週, BigDecimal 日数) {

    public static final int 週の能力 = 5;

    public boolean 超過() {
        return 日数.compareTo(BigDecimal.valueOf(週の能力)) > 0;
    }
}
