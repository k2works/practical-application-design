package com.example.productionmanagement.inventory.datasource;

import java.time.LocalDate;

/** 製品ごとに合計した在庫の行。 */
public record 製品別在庫の行(String 品目コード, int 在庫数, int 引当済数, LocalDate 最終入出庫日) {
}
