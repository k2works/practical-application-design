package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.shared.CSVの文字;
import com.example.salesmanagement.stock.application.棚卸の表;
import java.util.List;

/**
 * 棚卸表の CSV。数える前の表（ロット・商品・期限・帳簿数）。ロット番号は人が入れるので、式として読まれないよう無害にする。
 */
final class 棚卸表のCSV {

    private static final List<String> 見出し = List.of("棚卸番号", "保管場所", "ロット番号", "商品コード", "期限", "帳簿数");

    private 棚卸表のCSV() {
    }

    static String 作る(棚卸の表 表) {
        StringBuilder csv = new StringBuilder(CSVの文字.BOM).append(String.join(",", 見出し)).append(CSVの文字.改行);
        String 番号 = 表.棚卸().番号().値();
        String 場所 = 表.棚卸().場所().コード();
        表.帳簿().行().forEach(行 -> csv.append(String.join(",",
                CSVの文字.書く(番号), CSVの文字.書く(場所), CSVの文字.書く(行.ロット().ロット().値()),
                CSVの文字.書く(行.ロット().商品().値()), 行.期限().日().toString(), Integer.toString(行.残数())))
                .append(CSVの文字.改行));
        return csv.toString();
    }
}
