package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.仕訳金額;
import com.example.accounting.shared.勘定科目コード;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳貸借明細。
 * 借方か貸方の 1 件。取引先と製品は内訳に持つ。
 */
@ValueObject
public record 仕訳貸借明細(貸借区分 側, 勘定科目コード 科目, 仕訳金額 金額, 税区分コード 税区分, 内訳 内訳) {

    /** 取引先も製品も指定しない明細。 */
    public 仕訳貸借明細(貸借区分 側, 勘定科目コード 科目, 仕訳金額 金額, 税区分コード 税区分) {
        this(側, 科目, 金額, 税区分, com.example.accounting.journal.domain.内訳.なし());
    }
}
