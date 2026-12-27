package com.example.accounting.ledger.domain;

import com.example.accounting.journal.domain.内訳;
import com.example.accounting.shared.勘定科目コード;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 元帳の条件。
 * どの科目の明細を、どの取引先と製品に絞って見るか。
 */
@ValueObject
public record 元帳の条件(勘定科目コード 科目, 内訳 内訳) {
}
