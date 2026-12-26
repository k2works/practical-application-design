package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 標準工程の 1 つの工程と、その設備候補、1 日の加工数、段取の基準。1 日の加工数は、決めていなければ null。 */
@ValueObject
public record 工程の基準(工程コード 工程, 設備候補 設備候補, 基準日程 基準日程, 段取の基準 段取) {
}
