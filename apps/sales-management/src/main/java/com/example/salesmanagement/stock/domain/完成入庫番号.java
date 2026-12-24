package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 完成入庫番号。採番された完成入庫の識別子。
 */
@ValueObject
public record 完成入庫番号(String 値) {

    public 完成入庫番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("完成入庫番号がありません");
        }
    }
}
