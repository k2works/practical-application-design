package com.example.accounting.ledger.presentation;

/**
 * 元帳の行の表示。
 */
public record 元帳の行の表示(
        int journalId, String entryDate, String journalNumber, String description, String mark,
        String counter,
        String debit, String credit, String balance) {
}
