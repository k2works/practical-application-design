package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ロット番号。商品ごとに一意（商品コードとの組で一意）。
 */
@ValueObject
public record ロット番号(String 値) {

    public ロット番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("ロット番号がありません");
        }
    }
}
