package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.仕訳金額;
import com.example.accounting.shared.勘定科目コード;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳貸借明細。
 * 借方か貸方の 1 件。取引先と製品は IT3 で足す。
 */
@ValueObject
public record 仕訳貸借明細(貸借区分 側, 勘定科目コード 科目, 仕訳金額 金額, 税区分コード 税区分) {
}
