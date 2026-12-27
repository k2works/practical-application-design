package com.example.accounting.master.datasource;

/**
 * 勘定科目マスタの行。
 */
public record 勘定科目の行(
        String 勘定科目コード, String 勘定科目名, String 取引要素区分, String 集計区分, String 費用区分, int 表示順,
        Boolean 有効, Boolean 取引先必須) {
}
