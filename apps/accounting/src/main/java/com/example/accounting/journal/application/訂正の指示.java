package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;

/**
 * 訂正の指示。
 */
public record 訂正の指示(仕訳ID 元, 訂正の日付 日付, 訂正理由 理由, 訂正要求ID 要求) {
}
