package com.example.salesmanagement.retail.datasource;

import java.time.LocalDateTime;

/** 取消の一覧に出す販売の 1 行。 */
public record 販売の概要の行(
        String 番号, LocalDateTime 販売日時, String 顧客コード, long 合計, boolean 取消済み,
        String 先頭の商品名, int 点数, boolean 後入力) {
}
