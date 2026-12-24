package com.example.salesmanagement.sales.datasource;

import java.time.LocalDate;

/**
 * 売上の見出しの 1 行。
 */
public record 売上の行(
        String 番号,
        LocalDate 計上日,
        String 販路,
        String 発生元の種別,
        String 発生元の番号,
        String 担当者コード,
        String 顧客コード,
        String 顧客枝番,
        long 売上金額,
        long 消費税額,
        long 売上合計) {
}
