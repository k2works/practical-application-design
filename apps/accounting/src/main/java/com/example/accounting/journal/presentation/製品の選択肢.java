package com.example.accounting.journal.presentation;

import com.example.accounting.master.domain.製品;
import com.example.accounting.master.domain.税区分コード;

/**
 * 製品の選択肢。
 * 選んだときに入れる、既定の税区分を持つ。
 */
public record 製品の選択肢(String code, String label, String taxCode) {

    static 製品の選択肢 製品から作る(製品 対象) {
        return new 製品の選択肢(対象.コード().値(), 対象.コード().値() + " " + 対象.名称().値(),
                対象.既定の税区分().map(税区分コード::値).orElse(""));
    }
}
