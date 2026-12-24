package com.example.salesmanagement.product.datasource;

/**
 * 入荷できる商品の 1 行。店頭の販売単価を持たない。
 */
public record 入荷できる商品の行(String 商品コード, String 商品名, String 温度帯) {
}
