package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳 ID。
 * 保存したときに付く番号。利用者に見せる仕訳番号は、確定したときに付く。
 */
@ValueObject
public record 仕訳ID(int 値) {
}
