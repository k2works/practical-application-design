package com.example.salesmanagement.ecorder.datasource;

/** EC 注文の明細の読み出しの 1 行。 */
public record EC明細の行(String EC商品コード, Integer 数量, Long 金額) {
}
