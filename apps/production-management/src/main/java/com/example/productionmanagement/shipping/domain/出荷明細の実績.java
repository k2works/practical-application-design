package com.example.productionmanagement.shipping.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷明細ごとの、実際に納品した数。 */
@ValueObject
public record 出荷明細の実績(出荷明細 明細, int 数) {
}
