package com.example.productionmanagement.master.datasource;

/** 顧客の行。納品先は、既定が決まっていなければ null。 */
public record 顧客の行(
        String 取引先コード, String 取引先名, String 発注方式, String 納期条件区分, Integer 納品先番号, String 納品先名) {
}
