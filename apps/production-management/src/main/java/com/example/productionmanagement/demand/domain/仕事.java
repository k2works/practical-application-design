package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備コード;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** ある週に、ある工程で加工する数。ロットの残りは割り当てた設備を持ち、ロットにしていない需要は持たない。 */
@ValueObject
public record 仕事(製品コード 製品, 工程コード 工程, 設備コード 割当設備, LocalDate 週, BigDecimal 数) {
}
