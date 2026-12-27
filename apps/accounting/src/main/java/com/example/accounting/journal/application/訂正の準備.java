package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.訂正の日付;

/**
 * 訂正の準備。
 * 訂正の画面を開くときに決まる、元の仕訳と日付の既定。
 */
public record 訂正の準備(確定仕訳 元, 訂正の日付 日付) {
}
