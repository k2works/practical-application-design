package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込むデータの種類（US-13）。 */
@ValueObject
public enum 取込種別 {
    売上,
    給与
}
