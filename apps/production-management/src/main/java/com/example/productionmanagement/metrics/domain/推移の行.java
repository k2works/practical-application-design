package com.example.productionmanagement.metrics.domain;

import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの名前の推移。まとめた値は、大きい順に並べるのに使う。 */
@ValueObject
public record 推移の行(String 名前, 推移の値一覧 月の値, BigDecimal まとめた値) {
}
