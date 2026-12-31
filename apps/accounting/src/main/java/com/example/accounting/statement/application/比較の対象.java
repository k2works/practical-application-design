package com.example.accounting.statement.application;

import java.time.LocalDate;
import java.time.YearMonth;

/** 財務諸表と比べる対象（US-21）。 */
public enum 比較の対象 {
    前月,
    前年同月,
    前年度;

    /** 対象の月の末日。前年度は、前の年度の最後の月。 */
    LocalDate 末日(LocalDate 当期の末日, LocalDate 当期の期首) {
        return switch (this) {
            case 前月 -> YearMonth.from(当期の末日).minusMonths(1).atEndOfMonth();
            case 前年同月 -> YearMonth.from(当期の末日).minusYears(1).atEndOfMonth();
            case 前年度 -> 当期の期首.minusDays(1);
        };
    }
}
