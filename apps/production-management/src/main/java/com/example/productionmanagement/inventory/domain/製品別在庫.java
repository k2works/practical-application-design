package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの製品の、すべてのロットを合わせた在庫。 */
@ValueObject
public record 製品別在庫(製品コード 製品, int 在庫数, int 引当済数, LocalDate 最終入出庫日) {

    public int 未引当数() {
        return 在庫数 - 引当済数;
    }
}
