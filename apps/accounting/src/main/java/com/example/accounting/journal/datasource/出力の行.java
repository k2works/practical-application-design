package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.一覧の明細;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/**
 * 出力する明細の行。
 */
public record 出力の行(
        String journalNumber, LocalDate entryDate, String description, String side, String accountCode,
        BigDecimal amount, String taxCode, String partnerCode, String productCode) {

    一覧の明細 明細にする() {
        return new 一覧の明細(Optional.ofNullable(journalNumber), entryDate, description,
                new 貸借明細の行(0, side, accountCode, amount, taxCode, partnerCode, productCode).貸借明細にする());
    }
}
