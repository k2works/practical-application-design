package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.販路;
import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/** 販路ごとの、商品の販売数量と金額（税込。赤伝を引いた後）。 */
@ValueObject
public record 販路ごとの販売(販路 販路, BigDecimal 数量, long 金額) {
}
