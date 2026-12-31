package com.example.accounting.statement.presentation;

import com.example.accounting.statement.application.比較の列;
import java.time.LocalDate;

/** 比較の対象の列の見出し。 */
record 比較の見出し() {

    static String 列から作る(比較の列<?> 列) {
        LocalDate 末日 = 列.末日();
        return "%s（%d 年 %d 月）".formatted(列.対象().name(), 末日.getYear(), 末日.getMonthValue());
    }
}
