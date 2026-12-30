package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.一覧の仕訳;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * 一覧の行の表示。
 */
public record 一覧の行の表示(
        int id, String journalNumber, String entryDate, String description, String category, String amount,
        String status,
        boolean draft, boolean unbalanced,
        List<String> marks) {

    public 一覧の行の表示 {
        marks = List.copyOf(marks);
    }

    static 一覧の行の表示 仕訳から作る(一覧の仕訳 仕訳) {
        return new 一覧の行の表示(仕訳.番号().値(), 仕訳.仕訳番号().orElse("（下書き）"), 仕訳.起票日().toString(),
                仕訳.摘要(), 仕訳.区分().name(), NumberFormat.getIntegerInstance(Locale.JAPAN).format(仕訳.借方合計()), 状態の文(仕訳),
                仕訳.下書きである(), 仕訳.下書きである() && 仕訳.差額がある(), 仕訳.印().名前().toList());
    }

    private static String 状態の文(一覧の仕訳 仕訳) {
        if (!仕訳.下書きである()) {
            return "確定";
        }
        return 仕訳.差額がある() ? "下書き（差額あり）" : "下書き";
    }
}
