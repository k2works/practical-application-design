package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品と月ごとの、すでに生産ロットにした数。月は、ロットの最初の工程の予定日の月。 */
@ValueObject
public record ロット済の数(製品コード 製品, LocalDate 月, int 数量) {
}
