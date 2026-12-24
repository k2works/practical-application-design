package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 調整。棚卸で、履歴に追記する 1 件（ロット、棚卸増・棚卸減・廃棄、数量）。
 */
@ValueObject
public record 調整(ロット番号 ロット, 移動区分 区分, int 数量) {

    public 調整 {
        if (数量 <= 0) {
            throw new 業務ルール違反("調整の数量は 1 以上です");
        }
    }
}
