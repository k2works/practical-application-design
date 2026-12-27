package com.example.salesmanagement.ecorder.datasource;

/** 名寄せの行を足すときの値（SQL の引数をまとめる）。理由は、無ければ null。 */
public record 名寄せの追記(String 番号, String 顧客, String 種類, String 理由, String 操作者) {
}
