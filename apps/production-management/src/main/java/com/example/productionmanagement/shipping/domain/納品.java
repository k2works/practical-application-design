package com.example.productionmanagement.shipping.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの出荷の、すべての明細を納品した事実。 */
@ValueObject
public record 納品(出荷番号 出荷, 納品実績 実績) {
}
