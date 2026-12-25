package com.example.accounting.ledger.presentation;

import com.example.accounting.ledger.domain.試算表の行;
import com.example.accounting.shared.金額;

/**
 * 試算表の行の表示。
 * 金額は、桁を区切った文字にする。
 */
public record 試算表の行の表示(
        String code, String name, String side, String opening, String debit, String credit, String closing) {

    static 試算表の行の表示 行から作る(試算表の行 行) {
        return new 試算表の行の表示(行.コード().値(), 行.名称().値(), 行.残高の側().name(),
                桁を区切る(行.開始残高()), 桁を区切る(行.期間中().借方()), 桁を区切る(行.期間中().貸方()),
                桁を区切る(行.終了残高()));
    }

    static String 桁を区切る(金額 金額) {
        return "%,d".formatted(金額.値().toBigIntegerExact());
    }
}
