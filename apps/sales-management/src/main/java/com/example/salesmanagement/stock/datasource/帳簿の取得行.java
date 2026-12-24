package com.example.salesmanagement.stock.datasource;

import java.time.LocalDate;

/**
 * 帳簿の 1 行（ロットの商品・番号・期限と、履歴から導いた残数）。
 */
public record 帳簿の取得行(String 商品コード, String ロット番号, LocalDate 期限, int 残数) {
}
