package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;

/** 出荷後キャンセルの対応済みの追記（SQL の入力）。 */
public record 対応済みの追記(String 番号, LocalDateTime 対応日時, String 操作者) {
}
