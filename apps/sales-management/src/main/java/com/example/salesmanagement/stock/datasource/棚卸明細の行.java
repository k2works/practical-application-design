package com.example.salesmanagement.stock.datasource;

/**
 * 棚卸明細データの 1 行。ロットは、商品コードとロット番号で結ぶ。
 */
public record 棚卸明細の行(String 棚卸番号, String 商品コード, String ロット番号, int 帳簿数, int 実数,
        String 差異理由, String 備考, boolean 廃棄) {
}
