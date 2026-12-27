package com.example.accounting.master.presentation;

import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.登録番号;

/**
 * 取引先の表示。
 * 一覧の 1 行。
 */
public record 取引先の表示(String code, String name, String kind, String registration, boolean active) {

    static 取引先の表示 取引先から作る(取引先 相手) {
        return new 取引先の表示(
                相手.コード().値(),
                相手.名称().値(),
                相手.区分().名称(),
                相手.番号().map(登録番号::値).orElse("-"),
                相手.有効());
    }
}
