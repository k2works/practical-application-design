package com.example.accounting.master.presentation;

/**
 * 勘定科目の入力。
 * 誤りがあったときに画面へ戻すため、入力されたままの文字を持つ。
 */
public record 勘定科目の入力(
        String code, String name, String element, String costCategory, String displayOrder, String partnerRequired) {

    public 勘定科目の入力 {
        code = 空なら空文字(code);
        name = 空なら空文字(name);
        element = 空なら空文字(element);
        costCategory = 空なら空文字(costCategory);
        displayOrder = 空なら空文字(displayOrder);
        partnerRequired = 空なら空文字(partnerRequired);
    }

    static 勘定科目の入力 空の入力() {
        return new 勘定科目の入力("", "", "", "", "", "");
    }

    private static String 空なら空文字(String 値) {
        return 値 == null ? "" : 値;
    }
}
