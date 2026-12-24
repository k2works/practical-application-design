package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 引当番号。採番された引当の識別子。
 */
@ValueObject
public record 引当番号(String 値) {

    public 引当番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("引当番号がありません");
        }
    }
}
