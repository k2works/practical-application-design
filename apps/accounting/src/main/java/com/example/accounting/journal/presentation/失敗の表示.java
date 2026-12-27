package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.一括確定の結果;
import java.util.List;

/**
 * 失敗の表示。
 * 確定できなかった下書きを、起票日と摘要で見分けられるようにする。
 */
public record 失敗の表示(int id, String entryDate, String description, String reason, boolean draft) {

    static List<失敗の表示> 結果から作る(一括確定の結果 結果, List<一覧の行の表示> 下書き) {
        return 結果.できなかった().stream().map(失敗 -> 一件を作る(失敗, 下書き)).toList();
    }

    private static 失敗の表示 一件を作る(一括確定の結果.失敗 失敗, List<一覧の行の表示> 下書き) {
        int 番号 = 失敗.番号().値();
        return 下書き.stream().filter(行 -> 行.id() == 番号).findFirst()
                .map(行 -> new 失敗の表示(番号, 行.entryDate(), 行.description(), 失敗.理由(), true))
                .orElseGet(() -> new 失敗の表示(番号, "", "", 失敗.理由(), false));
    }
}
