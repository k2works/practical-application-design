package com.example.salesmanagement.stock.datasource;

/**
 * 期限閾値マスタの 1 行（温度帯と、期限間近とする残日数）。
 */
public record 閾値の行(String 温度帯, int 閾値日数) {
}
