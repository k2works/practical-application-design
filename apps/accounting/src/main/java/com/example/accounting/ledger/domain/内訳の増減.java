package com.example.accounting.ledger.domain;

import com.example.accounting.journal.domain.内訳;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 内訳の増減。
 * 1 つの勘定科目・取引先・製品の組に足す、借方と貸方の額。
 */
@ValueObject
public record 内訳の増減(勘定科目コード 科目, 内訳 内訳, 金額 借方, 金額 貸方) {
}
