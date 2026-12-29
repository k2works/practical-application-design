package com.example.salesmanagement.ecorder.datasource;

/** 複数の注文の明細をまとめて読んだときの 1 行（どの注文の明細かを持つ）。 */
public record EC注文別の明細の行(String 番号, String EC商品コード, Integer 数量, Long 金額) {
}
