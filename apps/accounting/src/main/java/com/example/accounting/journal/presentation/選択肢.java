package com.example.accounting.journal.presentation;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.税区分;

/**
 * 選択肢。
 * 選択の欄の 1 件。
 */
public record 選択肢(String code, String label) {

    static 選択肢 科目から作る(勘定科目 科目) {
        return new 選択肢(科目.コード().値(), 科目.コード().値() + " " + 科目.名称().値());
    }

    static 選択肢 税区分から作る(税区分 区分) {
        return new 選択肢(区分.コード().値(), 区分.名称());
    }
}
