package com.example.accounting.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 貸借区分。
 * 借方と貸方。科目では、通常の残高の側を表す。
 */
@ValueObject
public enum 貸借区分 {
    借方,
    貸方
}
