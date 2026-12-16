package com.example.salesmanagement.retail.datasource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 期間の販売の明細の 1 行（販売または取消）。 */
public record 期間の明細の行(
        String 販売番号, String 控え番号, LocalDateTime 日時, boolean 取消, boolean 後入力, int 行番号,
        String 商品コード, String 商品名, BigDecimal 数量, String 単位, long 金額) {
}
