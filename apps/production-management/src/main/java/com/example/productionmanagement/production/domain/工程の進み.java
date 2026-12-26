package com.example.productionmanagement.production.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 工程を、いま始められるか。 */
@ValueObject
public enum 工程の進み {
    前工程未完了,
    着手できる,
    完了
}
