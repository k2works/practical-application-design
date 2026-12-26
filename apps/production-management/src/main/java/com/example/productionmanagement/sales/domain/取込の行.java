package com.example.productionmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** ファイルの 1 行。検証前の値。 */
@ValueObject
public record 取込の行(int 行番号, String 顧客側製品コード, String 数量, String 発注日) {
}
