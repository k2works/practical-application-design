package com.example.salesmanagement.product.application;

import java.util.Iterator;
import java.util.List;

/**
 * ファイルから読めた商品の一覧。行の順。
 */
public record 取込の商品一覧(List<取込の商品> 商品) implements Iterable<取込の商品> {

    public 取込の商品一覧 {
        商品 = List.copyOf(商品);
    }

    public int 件数() {
        return 商品.size();
    }

    @Override
    public Iterator<取込の商品> iterator() {
        return 商品.iterator();
    }
}
