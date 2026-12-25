package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 企画番号。採番された商品企画の識別子。
 */
@ValueObject
public record 企画番号(String 値) {

    public 企画番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("企画番号がありません");
        }
    }
}
