package com.example.productionmanagement.inventory.datasource;

/** 在庫の単位と、その数。 */
public record 調整する在庫の行(String 品目コード, String 作業指示番号, int 在庫数, int 引当済数) {
}
