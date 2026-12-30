package com.example.accounting.journal.datasource;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 仕訳一覧の行。
 */
public record 一覧の行(
        int id, String journalNumber, LocalDate entryDate, String description, String category, BigDecimal debit,
        BigDecimal credit,
        boolean red, boolean black, boolean corrected) {
}
