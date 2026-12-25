package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.確定仕訳;
import java.math.BigDecimal;

/**
 * 確定の応答。
 */
public record 確定の応答(int id, String status, String journalNumber, BigDecimal debitTotal, BigDecimal creditTotal) {

    static 確定の応答 仕訳から作る(確定仕訳 仕訳) {
        仕訳明細の集まり 明細 = 仕訳.内容().明細();
        return new 確定の応答(仕訳.番号().値(), "確定", 仕訳.通し番号().値(),
                明細.借方の合計().値(), 明細.貸方の合計().値());
    }
}
