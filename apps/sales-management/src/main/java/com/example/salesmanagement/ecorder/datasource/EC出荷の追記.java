package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;

/** 出荷の記録の追記（SQL の入力）。 */
public record EC出荷の追記(String 番号, String 配送方法, String 配送番号, LocalDateTime 出荷日時, String 操作者) {
}
