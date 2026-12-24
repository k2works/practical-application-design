package com.example.salesmanagement.stock.datasource;

import java.time.LocalDateTime;

/**
 * 入出庫履歴データの 1 行（入荷入庫）。ロットは、商品コードとロット番号で結ぶ。
 */
public record 入庫の行(String 商品コード, String ロット番号, int 数量, LocalDateTime 日時, String 伝票番号) {
}
