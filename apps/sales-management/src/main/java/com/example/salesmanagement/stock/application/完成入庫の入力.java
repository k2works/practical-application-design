package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.stock.domain.原料の使用の一覧;
import com.example.salesmanagement.stock.domain.再送防止の識別子;
import java.time.LocalDate;

/**
 * 補充入庫画面の入力。ロット番号が空なら発番する。原料は 0 件以上。
 * 再送防止の識別子があるときは、同じ識別子の入力が二重に届いても、記録は 1 件（ADR-020）。
 */
public record 完成入庫の入力(
        商品コード 商品コード, int 数量, LocalDate 期限, String ロット番号, String 保管場所コード,
        原料の使用の一覧 原料, 再送防止の識別子 識別子) {
}
