package com.example.productionmanagement.export.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 何を、どの期間で出力するか。 */
@ValueObject
public record 出力の依頼(出力の種類 種類, 出力の期間 期間) {
}
