package com.example.salesmanagement.sales.domain;

import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/** 期間の、商品区分ごとの売上。同じ区分でも、単位（g・個）が違えば別の行。 */
@ValueObject
public record 区分の売上(String 区分, String 単位, BigDecimal 数量, long 金額) {
}
