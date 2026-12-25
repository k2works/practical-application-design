package com.example.salesmanagement.productplan.datasource;

/** 企画に紐づいたロットの 1 行（ロットの指し方だけ。期限と残数は在庫から読む）。 */
public record 紐づいたロットの行(String 商品コード, String ロット番号) {
}
