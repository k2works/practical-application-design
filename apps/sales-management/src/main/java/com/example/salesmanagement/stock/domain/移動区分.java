package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 移動区分。在庫の動きの種類と、残数への影響。出庫は、引当で減っているので残数を変えない。
 */
@ValueObject
public enum 移動区分 {
    入荷入庫(1), 引当(-1), 引当取消(1), 出庫(0), 製造使用(-1), 製造入庫(1), 棚卸増(1), 棚卸減(-1), 廃棄(-1);

    private final int 影響の向き;

    移動区分(int 影響の向き) {
        this.影響の向き = 影響の向き;
    }

    public int 残数への影響(int 数量) {
        return 影響の向き * 数量;
    }
}
