package com.example.accounting.statement.presentation;

import com.example.accounting.statement.application.損益計算書の照会結果;
import java.time.LocalDate;
import java.util.List;

/**
 * 損益計算書の表示。
 */
public record 損益計算書の表示(String range, LocalDate from, boolean provisional, List<行の表示> rows) {

    public 損益計算書の表示 {
        rows = List.copyOf(rows);
    }

    static 損益計算書の表示 結果から作る(損益計算書の照会結果 結果, LocalDate 末日) {
        return new 損益計算書の表示(日付を表す(結果.開始日()) + "から " + 日付を表す(末日) + "まで", 結果.開始日(), 結果.暫定(),
                結果.表().行().stream().map(行の表示::行から作る).toList());
    }

    private static String 日付を表す(LocalDate 日付) {
        return "%d 年 %d 月 %d 日".formatted(日付.getYear(), 日付.getMonthValue(), 日付.getDayOfMonth());
    }
}
