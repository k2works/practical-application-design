package com.example.accounting.ledger.domain;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 科目の増減。
 * 1 つの勘定科目に足す、借方と貸方の額。
 */
@ValueObject
public record 科目の増減(勘定科目コード 科目, 金額 借方, 金額 貸方) {
}
