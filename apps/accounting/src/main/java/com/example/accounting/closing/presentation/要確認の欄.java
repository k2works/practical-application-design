package com.example.accounting.closing.presentation;

import com.example.accounting.journal.domain.要確認の仕訳;

/** 訂正と決算整理の一覧の 1 行。 */
public record 要確認の欄(String 区分, int 番号, String 仕訳番号, String 起票日, String 金額, String 説明) {

    static 要確認の欄 仕訳から作る(要確認の仕訳 仕訳) {
        return new 要確認の欄(仕訳.区分().name(), 仕訳.番号().値(), 仕訳.仕訳番号(), 仕訳.起票日().toString(),
                "%,d".formatted(仕訳.金額().toBigInteger()), 仕訳.説明());
    }
}
