package com.example.salesmanagement.retail.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 下書きを評価した結果。販売できる明細と、確定できない理由。
 */
@ValueObject
public record 下書きの評価(販売明細の集まり 明細, 確定できない理由 理由) {

    public boolean 確定できる() {
        return 理由.無い();
    }
}
