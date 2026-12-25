package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳番号。
 * 確定したときに付く、年度ごとの連番。欠番を作らない。
 */
@ValueObject
public record 仕訳番号(String 値) {
}
