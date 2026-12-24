package com.example.salesmanagement.stock.datasource;

import java.time.LocalDate;

/**
 * 在庫照会の 1 行（ロットの商品・番号・保管場所・温度帯・在庫区分・期限と、履歴から導いた残数）。
 */
public record 在庫の取得行(
        String 商品コード, String ロット番号, String ロケーションコード, String 温度帯, String 在庫区分,
        LocalDate 期限, int 残数) {
}
