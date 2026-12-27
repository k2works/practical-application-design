package com.example.accounting.master.presentation;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.master.domain.集計区分;

/**
 * 勘定科目の表示。
 * 一覧の 1 行。
 */
public record 勘定科目の表示(
        String code, String name, String element, String costCategory, String level, int displayOrder,
        boolean active, boolean editable, boolean partnerRequired) {

    static 勘定科目の表示 科目から作る(勘定科目 科目) {
        return new 勘定科目の表示(
                科目.コード().値(),
                科目.名称().値(),
                科目.分類().要素().name(),
                科目.分類().費用の区分().map(費用区分::name).orElse("-"),
                科目.集計() == 集計区分.計上科目 ? "仕訳に使う" : "見出し",
                科目.表示順().値(),
                科目.有効(),
                科目.仕訳に使える(),
                科目.取引先必須());
    }
}
