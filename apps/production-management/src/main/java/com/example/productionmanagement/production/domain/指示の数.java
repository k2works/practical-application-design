package com.example.productionmanagement.production.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの工程の指示に出す数。残数は残りの数、予定数はこの工程で作る数。 */
@ValueObject
public record 指示の数(int 残数, int 予定数, boolean 前が一部完了) {
}
