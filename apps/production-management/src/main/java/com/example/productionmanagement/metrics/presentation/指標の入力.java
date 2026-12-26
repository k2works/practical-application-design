package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.metrics.domain.指標の期間;
import com.example.productionmanagement.shared.入力の文字列;
import java.time.LocalDate;
import java.util.Objects;

/** 指標の条件。はじめは、今日を含む月。 */
public record 指標の入力(String unit, String date, String customer) {

    private static final String 週 = "week";

    public 指標の入力 {
        unit = Objects.requireNonNullElse(unit, "month");
        date = Objects.requireNonNullElse(date, "");
        customer = Objects.requireNonNullElse(customer, "");
    }

    指標の期間 期間(LocalDate 今日) {
        LocalDate 日 = date.isBlank() ? 今日 : new 入力の文字列("日付", date).日付();
        return 週.equals(unit) ? 指標の期間.週(日) : 指標の期間.月(日);
    }
}
