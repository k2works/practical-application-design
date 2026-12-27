package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 一覧の条件。
 * すべての条件を満たす仕訳に絞る。
 */
@ValueObject
public record 一覧の条件(一覧の期間 期間, 仕訳の条件 仕訳, 明細の条件 明細, 金額の範囲 金額) {
}
