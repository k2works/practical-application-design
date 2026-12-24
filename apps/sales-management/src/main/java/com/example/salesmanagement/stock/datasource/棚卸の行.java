package com.example.salesmanagement.stock.datasource;

import java.time.LocalDate;

/**
 * 棚卸データの 1 行（棚卸番号・保管場所・開始日）。
 */
public record 棚卸の行(String 棚卸番号, String ロケーションコード, LocalDate 開始日) {
}
