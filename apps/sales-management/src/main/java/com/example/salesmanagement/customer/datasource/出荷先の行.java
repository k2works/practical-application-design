package com.example.salesmanagement.customer.datasource;

/** 出荷先マスタの 1 行（ギフト送付先）。 */
public record 出荷先の行(int 番号, String 宛名, String 住所, String 電話番号, boolean 有効) {
}
