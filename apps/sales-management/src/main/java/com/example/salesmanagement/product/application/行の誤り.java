package com.example.salesmanagement.product.application;

/**
 * 一括登録できなかった行と、その理由。
 */
public record 行の誤り(int 行番号, String 理由) {
}
