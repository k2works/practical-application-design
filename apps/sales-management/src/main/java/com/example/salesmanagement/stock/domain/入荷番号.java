package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 入荷番号。採番された入荷の識別子。
 */
@ValueObject
public record 入荷番号(String 値) {

    public 入荷番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("入荷番号がありません");
        }
    }
}
