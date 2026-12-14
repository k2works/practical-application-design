package com.example.salesmanagement.retail.domain;

/**
 * 下書きを評価した結果。販売できる明細と、確定できない理由。
 */
public record 下書きの評価(販売明細の集まり 明細, 確定できない理由 理由) {

    public boolean 確定できる() {
        return 理由.無い();
    }
}
