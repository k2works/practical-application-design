package com.example.accounting.journal.domain;

import com.example.accounting.shared.金額;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 金額の範囲。
 * 仕訳の借方合計で絞る範囲。
 */
@ValueObject
public record 金額の範囲(Optional<金額> 下限, Optional<金額> 上限) {
}
