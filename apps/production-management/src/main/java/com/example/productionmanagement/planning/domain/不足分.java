package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.sales.domain.受注残;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品ごとの、受注残に対して足りない数。 */
@ValueObject
public record 不足分(製品コード 製品コード, long 受注残, long 未引当在庫, long 計画中, LocalDate 最早納期) {

    /** 新しくロットを作る必要がある数。余るときは 0 とする。 */
    public long 不足数() {
        return Math.max(0, 受注残 - 未引当在庫 - 計画中);
    }
}
