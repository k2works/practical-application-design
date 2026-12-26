package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;

/** 出荷の記録の 1 行（SQL の結果）。 */
public record EC出荷の行(String 配送方法, String 配送番号, LocalDateTime 出荷日時) {
}
