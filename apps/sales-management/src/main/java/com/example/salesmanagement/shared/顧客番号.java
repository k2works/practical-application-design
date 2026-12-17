package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客を指す番号。採番した値（CST + 6 桁）。商品コードと同じく共有カーネルに置く（ADR-015）。 */
@ValueObject
public record 顧客番号(String 値) {

    /** 顧客マスタの枝番。最終消費者は 00（顧客マスタの列の注記と同じ）。販売・売上へ写すときは、ここから読む。 */
    private static final String 最終消費者の枝番 = "00";

    public 顧客番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("顧客番号がありません");
        }
    }

    /** この顧客の枝番。 */
    public String 枝番() {
        return 最終消費者の枝番;
    }
}
