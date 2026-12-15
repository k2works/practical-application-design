package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客を指す番号。採番した値（CST + 6 桁）。商品コードと同じく共有カーネルに置く（ADR-015）。 */
@ValueObject
public record 顧客番号(String 値) {

    public 顧客番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("顧客番号がありません");
        }
    }
}
