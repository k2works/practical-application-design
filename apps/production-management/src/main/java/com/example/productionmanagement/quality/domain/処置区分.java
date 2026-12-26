package com.example.productionmanagement.quality.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 不合格の分をどうするか。 */
@ValueObject
public enum 処置区分 {
    手直し,
    廃棄
}
