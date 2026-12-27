package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.一覧の条件;
import com.example.accounting.journal.domain.仕訳の状態;
import java.time.DateTimeException;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.Optional;

/**
 * 一覧の絞り込み。
 * 月と状態の指定。空や読めない指定は、絞らない。
 */
public record 一覧の絞り込み(String month, String status) {

    public 一覧の絞り込み {
        month = month == null ? "" : month;
        status = status == null ? "" : status;
    }

    一覧の条件 条件() {
        Optional<YearMonth> 月 = 月を読む();
        return new 一覧の条件(月.map(値 -> 値.atDay(1)), 月.map(YearMonth::atEndOfMonth),
                Arrays.stream(仕訳の状態.values()).filter(値 -> 値.name().equals(status)).findFirst());
    }

    private Optional<YearMonth> 月を読む() {
        try {
            return month.isEmpty() ? Optional.empty() : Optional.of(YearMonth.parse(month));
        } catch (DateTimeException _) {
            return Optional.empty();
        }
    }
}
