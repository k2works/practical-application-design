package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.製品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品ごとの、今月より後の予定ですでに生産ロットにした数。 */
@ValueObject
public record ロット済の数(製品コード 製品, int 数量) {
}
