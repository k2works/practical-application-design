package com.example.salesmanagement.product.application;

/**
 * 読み込んだファイル。商品として読めた行と、読めなかった行。
 */
public record 取込のファイル(取込の商品一覧 商品, 行の誤り一覧 読めない行) {
}
