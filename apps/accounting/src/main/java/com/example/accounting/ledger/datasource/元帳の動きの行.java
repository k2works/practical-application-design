package com.example.accounting.ledger.datasource;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳番号;
import com.example.accounting.journal.domain.訂正の印;
import com.example.accounting.ledger.domain.元帳の動き;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/**
 * 確定した仕訳の明細の行。counterCount は、反対側の科目の数。
 */
public record 元帳の動きの行(
        int journalId, LocalDate entryDate, String journalNumber, String description, String counterCode,
        int counterCount, BigDecimal debit, BigDecimal credit, boolean red, boolean black,
        boolean corrected) {

    元帳の動き 動きにする() {
        return new 元帳の動き(new 仕訳ID(journalId), entryDate, new 仕訳番号(journalNumber), description,
                new 訂正の印(red, black, corrected),
                Optional.of(counterCode).filter(コード -> counterCount == 1).map(勘定科目コード::new),
                new 金額(debit), new 金額(credit));
    }
}
