package com.example.accounting.journal.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 起票日。
 * 取引の日付。属する会計期間を決める。
 */
@ValueObject
public record 起票日(LocalDate 値) {
}
