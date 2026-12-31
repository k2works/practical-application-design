package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳の分類;
import com.example.accounting.journal.domain.新しい下書き;
import com.example.accounting.journal.domain.新しい赤伝;
import com.example.accounting.shared.操作者;
import java.time.LocalDate;

/**
 * 仕訳に足す行。
 */
public record 新しい仕訳の行(
        String requestId, LocalDate entryDate, LocalDate inputDate, int year, int month,
        String description, String category, int closing, String operator) {

    static 新しい仕訳の行 下書きから作る(新しい下書き 下書き, 操作者 操作者) {
        return new 新しい仕訳の行(下書き.要求().値(), 下書き.内容().日付().値(), 下書き.入力日(),
                下書き.期間().決算期().値(), 下書き.期間().月度().値(), 下書き.内容().摘要().値(),
                区分を読む(下書き.内容()), 印を読む(下書き.内容()), 操作者.ログインID());
    }

    /** 保存要求と入力日は、書き換えないので持たない。 */
    static 新しい仕訳の行 書き換える内容から作る(下書き仕訳 下書き, 操作者 操作者) {
        return new 新しい仕訳の行(null, 下書き.内容().日付().値(), null,
                下書き.期間().決算期().値(), 下書き.期間().月度().値(), 下書き.内容().摘要().値(),
                下書き.分類().区分().name(), 下書き.分類().決算仕訳() ? 1 : 0, 操作者.ログインID());
    }

    /** 摘要は、元の仕訳から写すので持たない。 */
    static 新しい仕訳の行 赤伝から作る(新しい赤伝 赤伝, String 要求, 操作者 操作者) {
        return new 新しい仕訳の行(要求, 赤伝.日付().値(), 赤伝.入力日(),
                赤伝.期間().決算期().値(), 赤伝.期間().月度().値(), null, null, 0, 操作者.ログインID());
    }

    private static String 区分を読む(仕訳の内容 内容) {
        return 仕訳の分類.入力した仕訳(内容).区分().name();
    }

    private static int 印を読む(仕訳の内容 内容) {
        return 仕訳の分類.入力した仕訳(内容).決算仕訳() ? 1 : 0;
    }
}
