package com.example.salesmanagement.retail.datasource;

import java.time.LocalDate;

/** 取消の対象にする販売の 1 行。 */
public record 取消の対象の行(long 販売ID, LocalDate 販売日, boolean 取消済み) {
}
