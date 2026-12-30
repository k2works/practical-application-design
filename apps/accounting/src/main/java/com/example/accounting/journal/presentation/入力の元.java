package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.application.版のある下書き;
import java.util.List;

/**
 * 入力の元。
 * 仕訳入力の画面を開くときの値。新しい入力では、すべて空にする。
 */
public record 入力の元(
        Integer id, Integer version, String entryDate, String description, List<画面の明細> lines,
        boolean adjustment) {

    public 入力の元 {
        lines = List.copyOf(lines);
    }

    static 入力の元 新しい入力() {
        return new 入力の元(null, null, "", "", List.of(), false);
    }

    static 入力の元 新しい決算整理(String 起票日) {
        return new 入力の元(null, null, 起票日, "", List.of(), true);
    }

    static 入力の元 修正する下書きから作る(版のある下書き 対象) {
        仕訳の内容 内容 = 対象.下書き().内容();
        return new 入力の元(対象.下書き().番号().値(), 対象.版(), 内容.日付().値().toString(), 内容.摘要().値(),
                画面の明細.内容から作る(内容), 内容.決算整理());
    }

    /** 通常の仕訳の起票日は入れ直してもらうので空にする。決算整理は、対象の期間の末日にする。 */
    static 入力の元 複製する内容から作る(仕訳の内容 内容, String 決算整理の日付) {
        return new 入力の元(null, null, 内容.決算整理() ? 決算整理の日付 : "", 内容.摘要().値(),
                画面の明細.内容から作る(内容), 内容.決算整理());
    }
}
