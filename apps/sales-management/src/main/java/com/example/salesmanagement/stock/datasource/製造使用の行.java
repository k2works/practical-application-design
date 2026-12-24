package com.example.salesmanagement.stock.datasource;

import java.time.LocalDateTime;

/**
 * 製造で使った原料の、ロットごとの履歴 1 行。
 */
public record 製造使用の行(String 商品コード, String ロット番号, int 数量, LocalDateTime 日時, String 伝票番号) {
}
