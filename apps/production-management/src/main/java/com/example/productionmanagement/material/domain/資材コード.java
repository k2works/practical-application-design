package com.example.productionmanagement.material.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 資材コード。登録のときに採番する。 */
@ValueObject
public record 資材コード(String 値) {
}
