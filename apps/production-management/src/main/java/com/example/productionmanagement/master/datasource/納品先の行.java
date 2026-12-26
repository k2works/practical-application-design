package com.example.productionmanagement.master.datasource;

/** 納品先の行。納品リードタイム日数は、決まっていなければ null。 */
public record 納品先の行(String 取引先コード, int 納品先番号, String 納品先名, Integer 納品リードタイム日数) {
}
