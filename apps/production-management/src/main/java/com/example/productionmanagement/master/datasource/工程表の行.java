package com.example.productionmanagement.master.datasource;

/** 工程表の行。決めていない項目は null。 */
public record 工程表の行(String 工程コード, Integer 基準加工数, Integer 段取時間, String 金型コード) {
}
