package com.example.salesmanagement.productplan.datasource;

import java.time.LocalDateTime;

/** 企画判断データの 1 行。 */
public record 企画の判断の行(String 区分, String 理由, LocalDateTime 日時) {
}
