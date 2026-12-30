package com.example.productionmanagement.diemaking.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 案件の記録の種類。 */
@ValueObject
public enum 記録の区分 {
    仕様確定,
    設計変更,
    試作承認,
    試作不承認
}
