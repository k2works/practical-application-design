package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;

/** 一覧の 1 行。顧客と配送先は読まない。 */
public record EC要約の行(String 番号, LocalDateTime 日時, String 状態, Integer 明細数, Boolean 結んだ) {
}
