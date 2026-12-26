package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.shared.入力の文字列;
import java.time.LocalDate;
import java.util.Objects;

/** 進捗ボードと日報の条件。日付の指定がなければ、今日。 */
public record 進捗の入力(String date, String machine, String product) {

    public 進捗の入力 {
        date = Objects.requireNonNullElse(date, "");
        machine = Objects.requireNonNullElse(machine, "");
        product = Objects.requireNonNullElse(product, "");
    }

    LocalDate 日(LocalDate 今日) {
        return date.isBlank() ? 今日 : new 入力の文字列("日付", date).日付();
    }
}
