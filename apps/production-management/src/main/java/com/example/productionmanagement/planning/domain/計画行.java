package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 計画の版に載せた、ロットの 1 つの工程。確定した時点の写し。 */
@ValueObject
public record 計画行(ロット番号 ロット番号, int 工順, int 数量, 工程の予定 予定) {
}
