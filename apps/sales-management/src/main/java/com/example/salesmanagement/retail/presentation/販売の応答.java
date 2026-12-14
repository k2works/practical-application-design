package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.domain.店頭販売;

/**
 * 記録した販売の応答。
 */
public record 販売の応答(String saleNumber, long subtotal, long tax, long totalIncludingTax) {

    public static 販売の応答 から(店頭販売 販売) {
        return new 販売の応答(
                販売.番号().値(),
                販売.明細().金額の合計().円(),
                販売.明細().消費税の合計().円(),
                販売.明細().税込の合計().円());
    }
}
