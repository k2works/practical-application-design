package com.example.salesmanagement.proposal.presentation;

import java.util.List;
import java.util.UUID;

/**
 * 画面から送る提案。商品は選んだものだけ。調理法は、自由入力があれば定型より優先する。
 * 購入なしを選ぶと、引き継いだ販売は付けない。
 */
public record 提案の入力(
        UUID requestId,
        String customer,
        List<String> productCodes,
        String cookingMethod,
        String cookingMethodFree,
        String reaction,
        String memo,
        String sale,
        Boolean noPurchase) {

    public 提案の入力 {
        productCodes = productCodes == null ? List.of() : List.copyOf(productCodes);
    }

    public 提案の要求 要求にする() {
        return new 提案の要求(
                requestId,
                customer,
                productCodes.stream().filter(コード -> !コード.isBlank()).toList(),
                空でなければ(cookingMethodFree) ? cookingMethodFree : cookingMethod,
                reaction,
                memo,
                Boolean.TRUE.equals(noPurchase) ? null : sale);
    }

    private static boolean 空でなければ(String 値) {
        return 値 != null && !値.isBlank();
    }
}
