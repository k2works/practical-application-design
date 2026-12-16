package com.example.salesmanagement.sales.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 売上日ごとの、商品の実績。区分はまだ持たない（商品のコンテキストから引く前の形）。 */
@ValueObject
public record 日別の実績(LocalDate 日, 売上の実績 実績) {
}
