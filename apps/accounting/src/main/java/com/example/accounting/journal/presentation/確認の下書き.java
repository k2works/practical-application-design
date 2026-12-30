package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.版のある下書き;
import com.example.accounting.journal.domain.仕訳の内容;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * 確認の下書き。
 * まとめて確定の確認で、1 件の下書きと明細を出す。見出しと版は、同じ読み取りから作る。
 */
public record 確認の下書き(int id, String entryDate, String description, String amount, boolean unbalanced,
        int version, String category, List<確認の明細> lines) {

    public 確認の下書き {
        lines = List.copyOf(lines);
    }

    static 確認の下書き 下書きから作る(int 番号, 版のある下書き 読んだ, List<確認の明細> 明細) {
        仕訳の内容 内容 = 読んだ.下書き().内容();
        return new 確認の下書き(番号, 内容.日付().値().toString(), 内容.摘要().値(),
                NumberFormat.getIntegerInstance(Locale.JAPAN).format(内容.明細().借方の合計().値()),
                !内容.明細().差額().一致している(), 読んだ.版(), 内容.決算整理() ? "決算整理" : "通常", 明細);
    }

    public String status() {
        return unbalanced ? "下書き（差額あり）" : "下書き";
    }
}
