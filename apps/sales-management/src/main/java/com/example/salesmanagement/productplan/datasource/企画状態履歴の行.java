package com.example.salesmanagement.productplan.datasource;

/** 企画状態履歴データの 1 行（企画番号と結んだもの）。 */
public record 企画状態履歴の行(String 企画番号, String 状態, String 理由) {
}
