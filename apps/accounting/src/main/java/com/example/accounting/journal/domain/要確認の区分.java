package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 締めの承認の前に確かめる仕訳の区分。 */
@ValueObject
public enum 要確認の区分 {
    訂正,
    決算整理
}
