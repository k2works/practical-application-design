package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 納期の決め方。 */
@ValueObject
public enum 納期条件区分 {
    納品指定日,
    発注日起算
}
