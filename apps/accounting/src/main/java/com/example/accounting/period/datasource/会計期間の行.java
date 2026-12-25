package com.example.accounting.period.datasource;

import java.time.LocalDate;

/**
 * 会計期間マスタの行。
 */
public record 会計期間の行(int 決算期, int 月度, LocalDate 開始日, LocalDate 終了日, String 会計期間状態) {
}
