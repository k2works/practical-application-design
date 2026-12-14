package com.example.salesmanagement.product.domain;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 商品の一覧。
 */
@ValueObject
public record 商品の一覧(List<商品> 商品) implements Iterable<商品> {

    public 商品の一覧 {
        商品 = List.copyOf(商品);
    }

    @Override
    public Iterator<商品> iterator() {
        return 商品.iterator();
    }
}
