package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.確定の指示;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.業務ルール違反;
import java.util.List;
import java.util.stream.IntStream;

/**
 * 一括確定の入力。
 * 確認の画面が送る、仕訳ごとの番号、版、確定の要求。
 */
public record 一括確定の入力(List<Integer> id, List<Integer> version, List<String> requestId) {

    public 一括確定の入力 {
        id = id == null ? List.of() : List.copyOf(id);
        version = version == null ? List.of() : List.copyOf(version);
        requestId = requestId == null ? List.of() : List.copyOf(requestId);
    }

    List<確定の指示> 指示() {
        if (version.size() != id.size() || requestId.size() != id.size()) {
            throw new 業務ルール違反("確定する内容が足りません。一覧から選び直してください。");
        }
        return IntStream.range(0, id.size())
                .mapToObj(順 -> new 確定の指示(new 仕訳ID(id.get(順)), version.get(順), new 確定要求ID(requestId.get(順))))
                .toList();
    }
}
