package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.金額;
import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取り消す前に確かめる、販売の明細の 1 行。販売した時点の商品名・数量・金額。 */
@ValueObject
public record 販売の明細(String 商品名, BigDecimal 数量, String 単位, 金額 金額) {
}
