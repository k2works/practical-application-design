package com.example.accounting.journal.presentation;

import java.util.List;

/**
 * 確認の下書き。
 * まとめて確定の確認で、1 件の下書きと明細を出す。
 */
public record 確認の下書き(一覧の行の表示 row, int version, List<確認の明細> lines) {

    public 確認の下書き {
        lines = List.copyOf(lines);
    }
}
