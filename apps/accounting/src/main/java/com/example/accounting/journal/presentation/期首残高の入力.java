package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.行番号;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * 期首残高の入力。
 * 科目と側と金額の行。税区分は、対象外に決まっている。
 */
public record 期首残高の入力(String requestId, List<明細の入力> lines) {

    private static final String 対象外 = "99";

    public 期首残高の入力 {
        lines = List.copyOf(Stream.ofNullable(lines).flatMap(List::stream)
                .map(行 -> 行 == null ? 明細の入力.空() : 行).toList());
    }

    仕訳明細の集まり 明細にする() {
        return new 仕訳明細の集まり(IntStream.range(0, lines.size()).mapToObj(順 -> {
            明細の入力 行 = lines.get(順);
            return new 明細の入力(行.side(), 行.accountCode(), 行.amount(), 対象外, null, null)
                    .明細にする(new 行番号(順 + 1));
        }).toList());
    }
}
