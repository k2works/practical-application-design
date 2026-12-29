package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;

/** 出荷指示のあとに取り消された注文の行（SQL の出力）。 */
public record 取り消された指示の行(String 番号, LocalDateTime 取り消した日時) {
}
