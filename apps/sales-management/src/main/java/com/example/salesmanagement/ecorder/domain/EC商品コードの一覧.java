package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 商品コードの集まり。 */
@ValueObject
public record EC商品コードの一覧(List<EC商品コード> 並び) {

    public EC商品コードの一覧 {
        並び = List.copyOf(並び);
    }

    public Stream<EC商品コード> 商品() {
        return 並び.stream();
    }

    public boolean 空か() {
        return 並び.isEmpty();
    }
}
