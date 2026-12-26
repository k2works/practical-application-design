package com.example.productionmanagement.inventory.datasource;

import java.time.LocalDate;

/** 棚卸データの 1 行。 */
public record 棚卸の行(String 番号, LocalDate 棚卸日, String 状態, int 版) {
}
