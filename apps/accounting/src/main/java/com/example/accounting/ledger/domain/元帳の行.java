package com.example.accounting.ledger.domain;

import com.example.accounting.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 元帳の行。
 * 1 件の動きと、その後の残高。
 */
@ValueObject
public record 元帳の行(元帳の動き 動き, 金額 残高) {
}
