package com.example.accounting.statement.presentation;

import com.example.accounting.statement.application.損益計算書の照会結果;
import com.example.accounting.statement.domain.財務諸表の行;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

/**
 * 損益計算書の表示。
 */
public record 損益計算書の表示(
        String range, LocalDate from, boolean provisional, List<String> compared, List<行の表示> rows) {

    public 損益計算書の表示 {
        compared = List.copyOf(compared);
        rows = List.copyOf(rows);
    }

    static 損益計算書の表示 結果から作る(損益計算書の照会結果 結果, LocalDate 末日) {
        List<財務諸表の行> 行 = 結果.表().行();
        return new 損益計算書の表示(日付を表す(結果.開始日()) + "から " + 日付を表す(末日) + "まで", 結果.開始日(), 結果.暫定(),
                結果.比較().stream().map(比較の見出し::列から作る).toList(),
                IntStream.range(0, 行.size())
                        .mapToObj(位置 -> 行の表示.行から作る(行.get(位置), 結果.比較().stream()
                                .map(列 -> 列.表().map(表 -> 表.行().get(位置).金額())).toList()))
                        .toList());
    }

    private static String 日付を表す(LocalDate 日付) {
        return "%d 年 %d 月 %d 日".formatted(日付.getYear(), 日付.getMonthValue(), 日付.getDayOfMonth());
    }
}
