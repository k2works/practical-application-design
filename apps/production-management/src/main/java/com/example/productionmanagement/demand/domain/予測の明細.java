package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品と月ごとの、顧客の予測の数。月は、その月の 1 日で表す。 */
@ValueObject
public record 予測の明細(製品コード 製品, LocalDate 月, int 数量) {
}
