package com.example.salesmanagement.productplan.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 試作の記録の種別。職人の試作と、店舗の評価（専務が店舗の様子を聞いて残す）。
 */
@ValueObject
public enum 評価の種別 {
    試作,
    店舗評価
}
