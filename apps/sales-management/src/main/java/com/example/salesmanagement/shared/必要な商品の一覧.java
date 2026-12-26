package com.example.salesmanagement.shared;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 引き当てるために必要な商品の集まり（1 つの EC 注文の全行）。 */
@ValueObject
public record 必要な商品の一覧(List<必要な商品> 並び) {

    public 必要な商品の一覧 {
        並び = List.copyOf(並び);
    }

    public Stream<必要な商品> 行() {
        return 並び.stream();
    }
}
