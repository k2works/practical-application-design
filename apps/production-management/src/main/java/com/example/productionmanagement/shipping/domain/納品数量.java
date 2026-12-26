package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注明細ごとの、納品した数。 */
@ValueObject
public record 納品数量(受注明細番号 受注明細, int 数) {
}
