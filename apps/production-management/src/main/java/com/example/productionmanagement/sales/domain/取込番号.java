package com.example.productionmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 発注ファイルの取込を指す番号。 */
@ValueObject
public record 取込番号(String 値) {
}
