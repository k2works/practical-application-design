package com.example.salesmanagement.ecorder.presentation;

import com.example.salesmanagement.ecorder.application.配送依頼の一覧;
import com.example.salesmanagement.shared.CSVの文字;
import java.util.List;

/**
 * 配送依頼の CSV（H22：列と形は仮。配送業者が決まったら直す）。届け先は人が入れた文字なので、式として読まれないよう無害にする。
 */
final class 配送依頼のCSV {

    private static final List<String> 見出し = List.of("注文番号", "配送方法", "届け先氏名", "電話番号", "配送先", "品目");

    private 配送依頼のCSV() {
    }

    static String 作る(配送依頼の一覧 一覧) {
        StringBuilder csv = new StringBuilder(CSVの文字.BOM).append(String.join(",", 見出し)).append(CSVの文字.改行);
        一覧.並び().forEach(行 -> csv.append(String.join(",",
                CSVの文字.書く(行.注文番号()), CSVの文字.書く(行.配送方法()), CSVの文字.書く(行.届け先氏名()),
                CSVの文字.書く(行.電話番号()), CSVの文字.書く(行.配送先()), CSVの文字.書く(行.品目())))
                .append(CSVの文字.改行));
        return csv.toString();
    }
}
