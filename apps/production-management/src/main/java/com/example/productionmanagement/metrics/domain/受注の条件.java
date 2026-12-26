package com.example.productionmanagement.metrics.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 受注一覧の絞り込み。顧客と製品はコードで、空なら絞り込まない。 */
@ValueObject
public record 受注の条件(String 顧客, String 製品, 納期の範囲 納期, 状態の絞り込み 状態) {
}
