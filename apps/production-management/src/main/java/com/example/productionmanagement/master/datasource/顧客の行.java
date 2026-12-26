package com.example.productionmanagement.master.datasource;

/** 顧客の行。納期日数と既定納品先番号は、決まっていなければ null。 */
public record 顧客の行(
        String 取引先コード, String 取引先名, String 顧客区分, String 発注方式, String 納期条件区分,
        Integer 納期日数, Integer 既定納品先番号, int 版) {
}
