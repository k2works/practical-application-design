package com.example.salesmanagement.retail.datasource;

import java.time.LocalDate;

/** 顧客ごとの最終来店日の 1 行。 */
public record 最終来店日の行(String 顧客コード, LocalDate 最終来店日) {
}
