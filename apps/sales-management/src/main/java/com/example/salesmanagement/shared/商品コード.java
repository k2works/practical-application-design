package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 商品コード。採番された識別子。
 */
@ValueObject
public record 商品コード(String 値) {

    public 商品コード {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("商品コードがありません");
        }
    }
}
