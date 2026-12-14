package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.domain.記録した販売;

/**
 * 記録した販売の応答。
 */
public record 販売の応答(String saleNumber, long subtotal, long tax, long totalIncludingTax) {

    public static 販売の応答 から(記録した販売 販売) {
        return new 販売の応答(
                販売.番号().値(),
                販売.金額().本体().円(),
                販売.金額().消費税().円(),
                販売.金額().税込().円());
    }
}
