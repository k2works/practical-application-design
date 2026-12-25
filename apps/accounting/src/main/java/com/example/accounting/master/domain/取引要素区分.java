package com.example.accounting.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 取引要素区分。
 * 財務諸表の種類、通常の残高の側、費用の区分の要否は、この区分から決まる。
 */
@ValueObject
public enum 取引要素区分 {
    資産(BSPL区分.BS, 貸借区分.借方),
    負債(BSPL区分.BS, 貸借区分.貸方),
    純資産(BSPL区分.BS, 貸借区分.貸方),
    収益(BSPL区分.PL, 貸借区分.貸方),
    費用(BSPL区分.PL, 貸借区分.借方);

    private final BSPL区分 財務諸表;
    private final 貸借区分 残高の側;

    取引要素区分(BSPL区分 財務諸表, 貸借区分 残高の側) {
        this.財務諸表 = 財務諸表;
        this.残高の側 = 残高の側;
    }

    public BSPL区分 bspl区分() {
        return 財務諸表;
    }

    public 貸借区分 貸借区分() {
        return 残高の側;
    }

    public boolean 費用区分が必須か() {
        return this == 費用;
    }
}
