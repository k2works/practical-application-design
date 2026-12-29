package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;

/** 配送番号の訂正の追記（SQL の入力）。 */
public record EC配送番号訂正の追記(String 番号, String 元, String 後, LocalDateTime 日時, String 操作者) {
}
