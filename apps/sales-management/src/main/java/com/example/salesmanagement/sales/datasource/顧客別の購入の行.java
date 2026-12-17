package com.example.salesmanagement.sales.datasource;

/** 顧客ごとの購入金額と購入回数の 1 行（赤伝は引いた値）。 */
public record 顧客別の購入の行(String 顧客コード, long 購入金額, long 購入回数) {
}
