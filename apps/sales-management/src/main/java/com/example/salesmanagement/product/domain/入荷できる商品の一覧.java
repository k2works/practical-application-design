package com.example.salesmanagement.product.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 入荷できる商品の並び。商品コードの順。 */
@ValueObject
public record 入荷できる商品の一覧(List<入荷できる商品> 商品) {

    public 入荷できる商品の一覧 {
        商品 = List.copyOf(商品);
    }
}
