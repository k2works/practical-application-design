package com.example.accounting.closing.presentation;

import com.example.accounting.closing.application.締めの対象;

/** 期間の一覧の 1 行。 */
public record 期間の欄(String 年度, int 決算期, int 月度, String 状態) {

    static 期間の欄 対象から作る(締めの対象 対象) {
        return new 期間の欄(対象.年度の名称(), 対象.期間().番号().決算期().値(),
                対象.期間().番号().月度().値(), 対象.期間().状態().name());
    }
}
