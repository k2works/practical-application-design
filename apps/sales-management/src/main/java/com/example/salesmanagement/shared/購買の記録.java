package com.example.salesmanagement.shared;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 購買履歴の 1 行。販売日・商品名・数量（単位つき）・金額。 */
@ValueObject
public record 購買の記録(LocalDate 販売日, String 商品名, String 数量, long 金額) {
}
