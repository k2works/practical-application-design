package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;

/** 出荷後キャンセルの追記（SQL の入力）。 */
public record 出荷後キャンセルの追記(String 番号, LocalDateTime 受信日時, String 操作者) {
}
