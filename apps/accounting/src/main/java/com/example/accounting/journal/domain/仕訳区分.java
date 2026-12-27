package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳区分。
 * 仕訳がどのようにできたかの区別。
 */
@ValueObject
public enum 仕訳区分 {
    通常,
    取込,
    決算整理,
    償却,
    訂正,
    期首残高,
    年次
}
