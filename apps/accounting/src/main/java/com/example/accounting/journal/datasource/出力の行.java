package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.一覧の明細;
import com.example.accounting.journal.domain.仕訳区分;
import com.example.accounting.journal.domain.訂正の印;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/**
 * 出力する明細の行。
 */
public record 出力の行(
        String journalNumber, LocalDate entryDate, String description, String category,
        String side, String accountCode,
        BigDecimal amount, String taxCode, String partnerCode, String productCode, boolean red, boolean black,
        boolean corrected) {

    一覧の明細 明細にする() {
        return new 一覧の明細(Optional.ofNullable(journalNumber), entryDate, description,
                仕訳区分.valueOf(category), new 訂正の印(red, black, corrected),
                new 貸借明細の行(0, side, accountCode, amount, taxCode, partnerCode, productCode).貸借明細にする());
    }
}
