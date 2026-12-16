package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.domain.販売ごとの明細の一覧;
import com.example.salesmanagement.retail.domain.販売ごとの明細の行;
import com.example.salesmanagement.shared.CSVの文字;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 販売ごとの明細の CSV。UTF-8（BOM 付き）。日時は空白区切り（IT7 Q17）。取消は負の数量・金額の行。
 * 文字の列は、式として読まれる先頭の文字（= + - @）の前に ' を足して無害にする。
 */
public final class 販売ごとの明細のCSV {

    private static final List<String> 見出し = List.of(
            "販売番号", "販売日時", "種別", "後入力", "行", "商品コード", "商品名", "数量または重量", "単位", "金額（税込）");

    private static final DateTimeFormatter 日時の形式 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private 販売ごとの明細のCSV() {
    }

    public static String 作る(販売ごとの明細の一覧 明細) {
        StringBuilder csv = new StringBuilder(CSVの文字.BOM).append(String.join(",", 見出し)).append(CSVの文字.改行);
        明細.出す行().forEach(行 -> csv.append(行(行)).append(CSVの文字.改行));
        return csv.toString();
    }

    private static String 行(販売ごとの明細の行 行) {
        return String.join(",",
                CSVの文字.書く(行.販売番号()),
                行.日時().format(日時の形式),
                行.取消() ? "取消" : "販売",
                行.後入力() ? "後入力" : "",
                Integer.toString(行.行番号()),
                CSVの文字.書く(行.商品コード()),
                CSVの文字.書く(行.商品名()),
                CSVの文字.数(行.数量()),
                CSVの文字.書く(行.単位()),
                Long.toString(行.金額()));
    }
}
