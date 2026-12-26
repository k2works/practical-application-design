package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品ごとの数量。載っていない製品は 0。 */
@ValueObject
public record 製品ごとの数量(Map<製品コード, Long> 値) {

    /** 在庫の表ができるまで（Bolt 1-5）、未引当在庫に使う。 */
    public static final 製品ごとの数量 なし = new 製品ごとの数量(Map.of());

    public 製品ごとの数量 {
        値 = Map.copyOf(値);
    }

    long 数量(製品コード コード) {
        return 値.getOrDefault(コード, 0L);
    }
}
