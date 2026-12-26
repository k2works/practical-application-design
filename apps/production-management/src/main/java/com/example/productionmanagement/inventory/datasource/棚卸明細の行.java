package com.example.productionmanagement.inventory.datasource;

/** 棚卸明細データの 1 行。 */
public record 棚卸明細の行(String 品目コード, int 帳簿数, Integer 実数, String 理由) {
}
