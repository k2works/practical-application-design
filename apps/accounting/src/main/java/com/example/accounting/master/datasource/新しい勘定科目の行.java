package com.example.accounting.master.datasource;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.shared.操作者;

/**
 * 勘定科目マスタに足す行。
 * 区分から決まる値も、列として残す（データモデル 4.1.2）。
 */
public record 新しい勘定科目の行(
        String code, String name, String shortName, String bspl, String side, String element,
        String level, String costCategory, int displayOrder, boolean partnerRequired, String operator) {

    static 新しい勘定科目の行 科目から作る(勘定科目 科目, 操作者 操作者) {
        取引要素区分 要素 = 科目.分類().要素();
        return new 新しい勘定科目の行(
                科目.コード().値(),
                科目.名称().値(),
                科目.名称().略名(),
                要素.bspl区分().name(),
                要素.貸借区分().name(),
                取引要素区分の値.データベースの値(要素),
                科目.集計().name(),
                科目.分類().費用の区分().map(費用区分::name).orElse(null),
                科目.表示順().値(),
                科目.取引先必須(),
                操作者.ログインID());
    }
}
