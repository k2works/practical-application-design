package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.商品コード;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 商品を登録した企画と、登録した商品の対応。 */
@ValueObject
public record 企画の商品の対応(Map<企画番号, 商品コード> 対応) {

    public 企画の商品の対応 {
        対応 = Map.copyOf(対応);
    }

    public Optional<商品コード> 商品(企画番号 番号) {
        return Optional.ofNullable(対応.get(番号));
    }

    public Stream<商品コード> 商品() {
        return 対応.values().stream();
    }
}
