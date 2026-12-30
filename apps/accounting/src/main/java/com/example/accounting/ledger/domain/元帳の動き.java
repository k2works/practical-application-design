package com.example.accounting.ledger.domain;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳番号;
import com.example.accounting.journal.domain.訂正の印;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 元帳の動き。
 * 確定した仕訳の、指定した科目の借方か貸方の 1 件。相手科目が複数なら空にする（諸口）。
 */
@ValueObject
public record 元帳の動き(
        仕訳ID 仕訳, LocalDate 起票日, 仕訳番号 通し番号, String 摘要, 訂正の印 印, Optional<勘定科目コード> 相手科目,
        金額 借方, 金額 貸方) {
}
