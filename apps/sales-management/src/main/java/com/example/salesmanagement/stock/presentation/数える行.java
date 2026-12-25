package com.example.salesmanagement.stock.presentation;

/**
 * 数える表の 1 行。帳簿数は今の残数。動いたロットは、前の入力を捨てて、数え直してもらう。
 */
public record 数える行(
        int 番号, String 商品コード, String ロット番号, String 期限, long 残日数, int 帳簿数, boolean 期限切れ, boolean 動いた,
        String 実数, String 理由, String 備考, boolean 廃棄) {
}
