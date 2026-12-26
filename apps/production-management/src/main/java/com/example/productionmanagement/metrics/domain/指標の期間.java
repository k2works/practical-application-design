package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import org.jmolecules.ddd.annotation.ValueObject;

/** 指標を数える期間。納期がこの中にある明細を数える。 */
@ValueObject
public record 指標の期間(LocalDate 開始, LocalDate 終了) {

    public static 指標の期間 週(LocalDate 日) {
        対象週 週 = 対象週.含む(日);
        return new 指標の期間(週.開始(), 週.終了());
    }

    public static 指標の期間 月(LocalDate 日) {
        return new 指標の期間(日.withDayOfMonth(1), 日.with(TemporalAdjusters.lastDayOfMonth()));
    }
}
