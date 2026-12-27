package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.訂正の指示;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * 訂正の入力。
 * 訂正の API が受け取る内容。明細がなければ、打ち消しだけ。
 */
public record 訂正の入力(
        String requestId, String entryDate, String reason, String description, List<明細の入力> lines) {

    public 訂正の入力 {
        lines = List.copyOf(Stream.ofNullable(lines).flatMap(List::stream)
                .map(行 -> 行 == null ? 明細の入力.空() : 行).toList());
    }

    訂正の指示 指示にする(仕訳ID 元) {
        訂正の日付 日付 = new 訂正の日付(下書きの入力.起票日を読む(entryDate).値());
        return new 訂正の指示(元, 日付, new 訂正理由(reason), new 訂正要求ID(requestId), 黒伝にする());
    }

    private Optional<仕訳の内容> 黒伝にする() {
        return Optional.of(lines).filter(行 -> !行.isEmpty())
                .map(行 -> new 下書きの入力(requestId, entryDate, "通常", description, 行, 0).内容にする());
    }
}
