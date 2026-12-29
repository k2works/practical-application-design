package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 科目の残高。
 * 取引先別の内訳を持つ科目について、利用者が入れた残高。内訳の合計と突き合わせる。
 */
@ValueObject
public record 科目の残高(勘定科目コード 科目, 貸借区分 側, 金額 額) {
}
