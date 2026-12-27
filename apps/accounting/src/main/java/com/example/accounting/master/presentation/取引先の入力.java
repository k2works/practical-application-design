package com.example.accounting.master.presentation;

/**
 * 取引先の入力。
 * 誤りがあったときに画面へ戻すため、入力されたままの文字を持つ。
 */
public record 取引先の入力(String code, String name, String kind, String registration) {

    public 取引先の入力 {
        code = 空なら空文字(code);
        name = 空なら空文字(name);
        kind = 空なら空文字(kind);
        registration = 空なら空文字(registration);
    }

    static 取引先の入力 空の入力() {
        return new 取引先の入力("", "", "", "");
    }

    private static String 空なら空文字(String 値) {
        return 値 == null ? "" : 値;
    }
}
