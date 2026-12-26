package com.example.productionmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 取込でできた受注。 */
@ValueObject
public record 取込の結果(String 取込番号, String ハッシュ, String 受注番号, int 明細数) {
}
