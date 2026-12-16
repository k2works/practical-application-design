package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.domain.監査ログの一覧;
import com.example.salesmanagement.security.domain.監査記録;
import com.example.salesmanagement.shared.CSVの文字;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/** 監査ログの CSV。UTF-8（BOM 付き）で、値は式として読まれない形にする。 */
public final class 監査ログのCSV {

    private static final List<String> 見出し = List.of("日時", "ログインID", "操作", "結果", "対象の表", "対象の行", "備考");

    /** 画面と同じ「日付 空白 時刻」。秒まで書く。 */
    private static final DateTimeFormatter 日時 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private 監査ログのCSV() {
    }

    public static String 作る(監査ログの一覧 一覧) {
        StringBuilder csv = new StringBuilder(CSVの文字.BOM).append(String.join(",", 見出し)).append(CSVの文字.改行);
        一覧.見せる記録().forEach(記録 -> csv.append(行(記録)).append(CSVの文字.改行));
        return csv.toString();
    }

    private static String 行(監査記録 記録) {
        return List.of(
                        日時.format(記録.日時()),
                        CSVの文字.書く(記録.ログインID()),
                        記録.操作().name(),
                        記録.結果().name(),
                        CSVの文字.書く(記録.対象().テーブル名()),
                        CSVの文字.書く(記録.対象().レコードID()),
                        CSVの文字.書く(記録.備考() == null ? "" : 記録.備考()))
                .stream()
                .collect(Collectors.joining(","));
    }
}
