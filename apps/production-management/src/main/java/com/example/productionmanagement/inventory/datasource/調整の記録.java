package com.example.productionmanagement.inventory.datasource;

import java.time.LocalDate;

/** 在庫調整を登録するときの、番号と日。 */
public record 調整の記録(String 調整番号, String 棚卸番号, LocalDate 日) {
}
