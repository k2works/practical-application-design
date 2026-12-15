package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売単位あたりの価格。計量売りは円/100g、個数売りは円/個。
 */
@ValueObject
public record 単価(金額 金額) {

    private static final long 上限の円 = 1_000_000;

    public 単価 {
        if (金額.円() <= 0) {
            throw new 業務ルール違反("単価は 1 円以上にしてください");
        }
        if (金額.円() > 上限の円) {
            throw new 業務ルール違反("単価は 1,000,000 円以下にしてください");
        }
    }
}
