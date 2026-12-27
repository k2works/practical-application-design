package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.訂正の説明;
import com.example.accounting.journal.domain.仕訳番号;

/**
 * 訂正の応答。
 * 黒伝がなければ、blackNumber は null。
 */
public record 訂正の応答(String originalNumber, String redNumber, String blackNumber) {

    static 訂正の応答 説明から作る(訂正の説明 説明) {
        return new 訂正の応答(説明.元().値(), 説明.赤伝().値(), 説明.黒伝().map(仕訳番号::値).orElse(null));
    }
}
