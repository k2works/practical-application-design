package com.example.productionmanagement.planning.datasource;

/** 製品ごとの、完成していないロットの対応数量。 */
public record 対応数量の行(String 品目コード, long 数量) {
}
