package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 製品コード。登録のときに採番する。 */
@ValueObject
public record 製品コード(String 値) {
}
