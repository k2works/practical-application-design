package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳の内容。
 * 利用者が入力する、起票日と摘要と明細。貸借が一致しなくても作れる。
 */
@ValueObject
public record 仕訳の内容(起票日 日付, 摘要 摘要, 仕訳明細の集まり 明細) {
}
