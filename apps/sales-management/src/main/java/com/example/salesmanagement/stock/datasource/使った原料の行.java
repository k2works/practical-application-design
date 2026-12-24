package com.example.salesmanagement.stock.datasource;

/**
 * 完成入庫で使った原料の 1 行（製造使用の履歴）。
 */
public record 使った原料の行(String 商品コード, String ロット番号, int 数量) {
}
