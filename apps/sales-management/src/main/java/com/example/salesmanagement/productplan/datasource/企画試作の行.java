package com.example.salesmanagement.productplan.datasource;

/** 企画試作データの 1 行（企画番号と結んだもの）。 */
public record 企画試作の行(String 企画番号, String 種別, String メモ, long 原価見込み) {
}
