package com.example.accounting.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * BSPL区分。
 * 貸借対照表と損益計算書のどちらの科目か。
 */
@ValueObject
public enum BSPL区分 {
    BS,
    PL
}
