package com.example.salesmanagement.productplan.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 週（月曜始まり）ごとの、商品の販売数量と金額（税込。赤伝を引いた後）。売れていない週は 0。 */
@ValueObject
public record 週ごとの販売(LocalDate 週の月曜, BigDecimal 数量, long 金額) {
}
