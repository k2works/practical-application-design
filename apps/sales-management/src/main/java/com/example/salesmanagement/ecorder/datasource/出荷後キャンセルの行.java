package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;

/** 出荷後キャンセルの行（SQL の出力）。 */
public record 出荷後キャンセルの行(String 番号, LocalDateTime 受信日時) {
}
