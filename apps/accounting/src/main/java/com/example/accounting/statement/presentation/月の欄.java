package com.example.accounting.statement.presentation;

import java.time.LocalDate;

/**
 * 月を選ぶ欄の 1 件。値は、月の末日。
 */
public record 月の欄(LocalDate endDate, String label) {

    static 月の欄 末日から作る(LocalDate 末日) {
        return new 月の欄(末日, "%d 年 %d 月".formatted(末日.getYear(), 末日.getMonthValue()));
    }
}
