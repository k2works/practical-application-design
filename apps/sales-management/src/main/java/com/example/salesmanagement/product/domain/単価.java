package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;

/**
 * 販売単位あたりの価格。計量売りは円/100g、個数売りは円/個。
 */
public record 単価(金額 金額) {

    public 単価 {
        if (金額.円() <= 0) {
            throw new 業務ルール違反("単価は 1 円以上にしてください");
        }
    }
}
