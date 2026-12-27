package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.訂正の説明;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳番号;
import java.time.format.DateTimeFormatter;

/**
 * 訂正の表示。
 * 詳細の画面に出す、訂正の 1 件。黒伝がなければ、黒伝の値は null。
 */
public record 訂正の表示(
        int originalId, String originalNumber, int redId, String redNumber, Integer blackId, String blackNumber,
        String reason, String correctedBy, String correctedAt) {

    private static final DateTimeFormatter 日時の形 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    static 訂正の表示 説明から作る(訂正の説明 説明) {
        return new 訂正の表示(説明.訂正().元().値(), 説明.元().値(), 説明.訂正().赤伝().値(), 説明.赤伝().値(),
                説明.訂正().黒伝().map(仕訳ID::値).orElse(null), 説明.黒伝().map(仕訳番号::値).orElse(null),
                説明.訂正().記録().理由().値(), 説明.訂正().記録().訂正者().ログインID(),
                日時の形.format(説明.訂正().記録().日時()));
    }
}
