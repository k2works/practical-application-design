package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客コード。取引先マスタの取引先コード。 */
@ValueObject
public record 顧客コード(String 値) {
}
