package com.example.accounting.journal.presentation;

import com.example.accounting.master.domain.勘定科目;

/**
 * 期首残高の行の表示。
 */
public record 期首残高の行の表示(String code, String name, boolean partnerRequired) {

    static 期首残高の行の表示 科目から作る(勘定科目 科目) {
        return new 期首残高の行の表示(科目.コード().値(), 科目.名称().値(), 科目.取引先必須());
    }
}
