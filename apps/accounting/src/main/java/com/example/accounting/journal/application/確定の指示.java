package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.確定要求ID;

/**
 * 確定の指示。
 * まとめて確定する仕訳の 1 件。
 */
public record 確定の指示(仕訳ID 番号, int 版, 確定要求ID 要求) {
}
