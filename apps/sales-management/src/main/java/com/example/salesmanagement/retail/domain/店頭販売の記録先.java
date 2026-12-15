package com.example.salesmanagement.retail.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 記録した店頭販売の識別子。売上は、元の伝票と明細をこの識別子で指す。明細の識別子は行の順に並ぶ。
 */
@ValueObject
public record 店頭販売の記録先(long 販売ID, 記録した明細 明細) {
}
