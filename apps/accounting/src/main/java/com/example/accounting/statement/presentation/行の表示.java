package com.example.accounting.statement.presentation;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import com.example.accounting.statement.domain.財務諸表の行;

/** 財務諸表の行の表示。マイナスは「△」で表す。code がある行は、総勘定元帳を開ける。 */
public record 行の表示(String name, String amount, boolean account, String code) {

    static 行の表示 行から作る(財務諸表の行 行) {
        return new 行の表示(行.名称(), 金額を表す(行.金額()), 行.科目の行(), 行.科目().map(勘定科目コード::値).orElse(null));
    }

    static String 金額を表す(金額 値) {
        String 数字 = "%,d".formatted(値.値().abs().toBigIntegerExact());
        return 値.負である() ? "△" + 数字 : 数字;
    }
}
