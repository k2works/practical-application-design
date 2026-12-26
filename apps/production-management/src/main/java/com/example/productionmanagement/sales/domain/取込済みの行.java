package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.顧客側製品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** 同じ発注日の取込で、登録済みの行。 */
@ValueObject
public record 取込済みの行(顧客側製品コード コード, int 数量) {
}
