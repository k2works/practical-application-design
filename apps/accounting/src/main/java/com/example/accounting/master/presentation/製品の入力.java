package com.example.accounting.master.presentation;

/**
 * 製品の入力。
 * 誤りがあったときに画面へ戻すため、入力されたままの文字を持つ。
 */
public record 製品の入力(String code, String name, String line, String newLine, String tax) {

    public 製品の入力 {
        code = 空なら空文字(code);
        name = 空なら空文字(name);
        line = 空なら空文字(line);
        newLine = 空なら空文字(newLine);
        tax = 空なら空文字(tax);
    }

    static 製品の入力 空の入力() {
        return new 製品の入力("", "", "", "", "");
    }

    private static String 空なら空文字(String 値) {
        return 値 == null ? "" : 値;
    }
}
