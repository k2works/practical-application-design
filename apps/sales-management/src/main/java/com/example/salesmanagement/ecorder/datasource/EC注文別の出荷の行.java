package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;

/** 複数の注文の出荷をまとめて読んだときの 1 行（どの注文の出荷かを持つ）。 */
public record EC注文別の出荷の行(String 番号, String 配送方法, String 配送番号, LocalDateTime 出荷日時) {
}
