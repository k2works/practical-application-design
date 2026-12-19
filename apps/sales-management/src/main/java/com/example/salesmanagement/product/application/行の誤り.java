package com.example.salesmanagement.product.application;

/**
 * 一括登録できなかった行と、その理由。商品名は、ファイルの行と照らし合わせるために持つ。
 */
public record 行の誤り(int 行番号, String 商品名, String 理由) {
}
