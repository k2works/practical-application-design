package com.example.productionmanagement.master.datasource;

/** 品目マスタの、製品の行。価格帯は、決めていなければ null。 */
public record 製品の行(String 品目コード, String 品名, String 製品区分, String 材質, String 価格帯, boolean 停止中, int 版) {
}
