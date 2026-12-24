package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 棚卸番号。採番された棚卸の識別子。
 */
@ValueObject
public record 棚卸番号(String 値) {

    public 棚卸番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("棚卸番号がありません");
        }
    }
}
