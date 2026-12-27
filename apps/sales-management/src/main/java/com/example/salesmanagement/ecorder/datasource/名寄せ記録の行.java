package com.example.salesmanagement.ecorder.datasource;

/** 名寄せの 1 行（読み取り用）。理由は、解除のときだけ（無ければ null）。 */
public record 名寄せ記録の行(String 注文番号, String 顧客番号, String 種類, String 理由) {
}
