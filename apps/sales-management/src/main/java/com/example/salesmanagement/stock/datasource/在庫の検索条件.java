package com.example.salesmanagement.stock.datasource;

import java.time.LocalDate;

/**
 * 在庫照会の SQL に渡す条件。空（null）の条件は絞らない。
 */
public record 在庫の検索条件(
        String 温度帯, String 在庫区分, String 商品コード, String ロケーションコード, LocalDate 期限の上限) {
}
