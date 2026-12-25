package com.example.salesmanagement.productplan.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 商品企画の一覧。企画番号の新しい順。
 */
@ValueObject
public record 商品企画の一覧(List<商品企画> 企画) {

    public 商品企画の一覧 {
        企画 = List.copyOf(企画);
    }
}
