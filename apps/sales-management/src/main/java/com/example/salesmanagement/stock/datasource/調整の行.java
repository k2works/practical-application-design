package com.example.salesmanagement.stock.datasource;

import java.time.LocalDateTime;

/**
 * 調整の履歴の 1 行。帳簿数は、追記してよい残数（これと違えば追記しない）。
 */
public record 調整の行(String 棚卸番号, String 商品コード, String ロット番号, String 区分, int 数量, int 帳簿数,
        LocalDateTime 日時) {
}
