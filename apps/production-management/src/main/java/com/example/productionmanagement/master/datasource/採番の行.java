package com.example.productionmanagement.master.datasource;

/** 採番の定義と、いま取った番号。 */
public record 採番の行(String プレフィックス, int 桁数, long 番号) {
}
