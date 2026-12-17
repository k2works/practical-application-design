package com.example.salesmanagement.retail.datasource;

import java.time.LocalDate;

/** 購買の条件に合う顧客ごとの、最終購入日と来店回数の 1 行。 */
public record 購買の実績の行(String 顧客コード, LocalDate 最終購入日, int 来店回数) {
}
