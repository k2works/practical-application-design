package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 同じ伝票番号の行をまとめた、1 件の仕訳の内容。 */
@ValueObject
public record 取込の伝票(String 伝票番号, 仕訳の内容 内容) {
}
