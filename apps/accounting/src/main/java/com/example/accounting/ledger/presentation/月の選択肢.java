package com.example.accounting.ledger.presentation;

import com.example.accounting.period.domain.会計期間;
import java.time.LocalDate;

/**
 * 月の選択肢。
 * 期間を選ぶ欄の 1 件。
 */
public record 月の選択肢(LocalDate startDate, LocalDate endDate, String label) {

    static 月の選択肢 期間から作る(会計期間 期間) {
        LocalDate 開始日 = 期間.範囲().開始日();
        return new 月の選択肢(開始日, 期間.範囲().終了日(),
                "%d 年 %d 月".formatted(開始日.getYear(), 開始日.getMonthValue()));
    }
}
