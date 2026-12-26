package com.example.productionmanagement.master.datasource;

/** 設備マスタの行。 */
public record 設備の行(String 設備コード, String 設備名, String 工程コード, boolean 段取あり, boolean 停止中, int 版) {
}
