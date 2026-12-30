package com.example.accounting.journal.datasource;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 要確認の仕訳の 1 行。 */
public record 要確認の行(String kind, int journalId, String journalNumber, LocalDate entryDate, BigDecimal amount,
                     BigDecimal correctedAmount, String note) {
}
