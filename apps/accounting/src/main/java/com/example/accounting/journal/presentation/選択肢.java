package com.example.accounting.journal.presentation;

import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.税区分;

/**
 * 選択肢。
 * 選択の欄の 1 件。
 */
public record 選択肢(String code, String label) {

    static 選択肢 取引先から作る(取引先 相手) {
        return new 選択肢(相手.コード().値(), 相手.コード().値() + " " + 相手.名称().値());
    }

    static 選択肢 税区分から作る(税区分 区分) {
        return new 選択肢(区分.コード().値(), 区分.名称());
    }
}
