package com.example.salesmanagement.sales.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 売上日ごとの、商品の売上。明細の CSV の 1 行になる。取消は、取り消した日に負の値で入る。 */
@ValueObject
public record 日別の売上(LocalDate 日, 商品の売上 商品) {
}
