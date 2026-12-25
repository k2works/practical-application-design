package com.example.salesmanagement.stock.datasource;

import java.time.LocalDate;

/**
 * 通知の一覧の 1 行（期限通知データと在庫ロットを結んだもの）。
 */
public record 通知の取得行(long 通知ID, String 商品コード, String ロット番号, String ロケーションコード, String 状態,
        LocalDate 通知日, LocalDate 期限, int 残数, boolean 既読) {
}
