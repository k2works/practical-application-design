package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 売上の発生元になった伝票の種別。Phase 1 で動くのは店頭販売だけ（ADR-016）。 */
@ValueObject
public enum 発生元の伝票種別 {
    店頭販売,
    受注,
    出荷
}
