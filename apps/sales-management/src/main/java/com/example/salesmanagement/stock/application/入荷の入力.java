package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDate;

/**
 * 入荷画面の入力。期限・理由・ロット番号は空でもよい（ロット番号が空なら発番する）。
 */
public record 入荷の入力(
        String 仕入先コード, 商品コード 商品コード, LocalDate 入荷日, int 入荷数量, int 受入数量,
        LocalDate 期限, String 理由, String ロット番号, String 保管場所コード) {
}
