package com.example.salesmanagement.sales.datasource;

import java.time.LocalDate;

/**
 * 売上の見出しの 1 行。
 */
public record 売上の行(
        String 番号,
        LocalDate 計上日,
        String 販路,
        String 元の販売番号,
        String 担当者コード,
        long 売上金額,
        long 消費税額,
        long 売上合計) {
}
