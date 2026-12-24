package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 保管場所。ロケーションマスタのコード（冷蔵庫、冷凍庫、店頭バックヤードなど）。
 */
@ValueObject
public record 保管場所(String コード) {

    public 保管場所 {
        if (コード == null || コード.isBlank()) {
            throw new 業務ルール違反("保管場所がありません");
        }
    }
}
