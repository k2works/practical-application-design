package com.example.productionmanagement.inventory.datasource;

/** 引当ごとの、出荷前の数の行。 */
public record 引当の残りの行(String 引当要求ID, String 品目コード, String 作業指示番号, int 残り) {
}
