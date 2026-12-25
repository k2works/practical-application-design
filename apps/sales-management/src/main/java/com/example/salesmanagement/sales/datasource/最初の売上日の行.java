package com.example.salesmanagement.sales.datasource;

import java.time.LocalDate;

/** 商品ごとの、最初の売上日の 1 行。 */
public record 最初の売上日の行(String 商品コード, LocalDate 日) {
}
