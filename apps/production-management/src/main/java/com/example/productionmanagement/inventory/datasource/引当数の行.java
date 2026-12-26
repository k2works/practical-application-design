package com.example.productionmanagement.inventory.datasource;

/** 受注明細ごとに合計した、出荷前の引当数の行。 */
public record 引当数の行(String 受注番号, int 受注行番号, int 引当数) {
}
