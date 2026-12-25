package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 発注方式。 */
@ValueObject
public enum 発注方式 {
    月次依頼,
    週次発注
}
