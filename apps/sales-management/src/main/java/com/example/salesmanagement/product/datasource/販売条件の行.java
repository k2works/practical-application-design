package com.example.salesmanagement.product.datasource;

import java.time.LocalDate;

/** 販路別販売単価の 1 行。 */
public record 販売条件の行(String 販路, LocalDate 適用開始日, LocalDate 適用終了日, long 販売単価) {
}
