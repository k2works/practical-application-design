package com.example.accounting.period.presentation;

import com.example.accounting.period.domain.会計期間;
import java.time.LocalDate;

/**
 * 会計期間の表示。
 * 一覧の 1 行。
 */
public record 会計期間の表示(String year, int month, LocalDate startDate, LocalDate endDate, String status) {

    static 会計期間の表示 期間から作る(String 年度の名称, 会計期間 期間) {
        return new 会計期間の表示(年度の名称, 期間.番号().月度().値(),
                期間.範囲().開始日(), 期間.範囲().終了日(), 期間.状態().name());
    }
}
