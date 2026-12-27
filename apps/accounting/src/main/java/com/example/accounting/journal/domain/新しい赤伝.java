package com.example.accounting.journal.domain;

import com.example.accounting.shared.会計期間ID;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 新しい赤伝。
 * まだ記帳していない打ち消し。摘要と明細は、元の仕訳から写す。
 */
@ValueObject
public record 新しい赤伝(仕訳ID 元, 訂正の日付 日付, 会計期間ID 期間, LocalDate 入力日) {
}
