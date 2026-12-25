package com.example.productionmanagement.master.datasource;

/** 採番の定義と、いま取った番号。区切りは、年月か年月日。区切らない採番では空。 */
public record 採番の行(String プレフィックス, String 区切り, int 桁数, long 番号) {
}
