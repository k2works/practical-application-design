package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.金額;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 構成商品の原価の集まり。
 */
@ValueObject
public record 原価の一覧(List<構成の原価> 行) {

    public 原価の一覧 {
        行 = List.copyOf(行);
    }

    /** 原価 × 数量の合計（US-05）。原価が未登録の商品があれば、出さない。 */
    public Optional<金額> 参考原価() {
        if (行.stream().anyMatch(項目 -> 項目.原価() == null)) {
            return Optional.empty();
        }
        return Optional.of(行.stream()
                .map(項目 -> 項目.原価().掛ける(項目.数量()))
                .reduce(金額.零, 金額::足す));
    }
}
