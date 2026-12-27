package com.example.accounting.journal.domain;

import com.example.accounting.shared.勘定科目コード;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 明細の条件。
 * どれかの明細が当てはまる仕訳に絞る条件。
 */
@ValueObject
public record 明細の条件(Optional<勘定科目コード> 科目, 内訳 内訳) {
}
