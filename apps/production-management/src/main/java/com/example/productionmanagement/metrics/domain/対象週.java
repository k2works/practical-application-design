package com.example.productionmanagement.metrics.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import org.jmolecules.ddd.annotation.ValueObject;

/** 月曜から日曜までの 1 週間。 */
@ValueObject
public record 対象週(LocalDate 開始) {

    public static 対象週 含む(LocalDate 日) {
        return new 対象週(日.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
    }

    public LocalDate 終了() {
        return 開始.plusDays(6);
    }
}
