package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 在庫の動き。入出庫履歴の 1 行（区分と数量）。
 */
@ValueObject
public record 在庫の動き(移動区分 区分, int 数量) {

    public 在庫の動き {
        if (数量 <= 0) {
            throw new 業務ルール違反("在庫の動きの数量は 1 以上です");
        }
    }
}
