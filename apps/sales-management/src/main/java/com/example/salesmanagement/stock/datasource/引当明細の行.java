package com.example.salesmanagement.stock.datasource;
/**
 * 引当明細データの 1 行。ロットは、商品コードとロット番号で結ぶ。
 */
public record 引当明細の行(String ロット番号, int 数量) {
}
