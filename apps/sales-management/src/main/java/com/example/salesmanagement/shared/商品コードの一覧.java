package com.example.salesmanagement.shared;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 商品コードの並び。販売した商品を、他のコンテキストへ渡すときに使う。 */
@ValueObject
public record 商品コードの一覧(List<商品コード> コード) implements Iterable<商品コード> {

    public 商品コードの一覧 {
        コード = List.copyOf(コード);
    }

    @Override
    public Iterator<商品コード> iterator() {
        return コード.iterator();
    }
}
