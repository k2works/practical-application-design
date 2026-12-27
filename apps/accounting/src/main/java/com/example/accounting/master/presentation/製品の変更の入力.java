package com.example.accounting.master.presentation;

/**
 * 製品の変更の入力。
 * 開いたときの版を持ち、ほかの人の更新を上書きしないようにする。
 */
public record 製品の変更の入力(String name, String line, String newLine, String tax, int version) {

    public 製品の変更の入力 {
        name = 空なら空文字(name);
        line = 空なら空文字(line);
        newLine = 空なら空文字(newLine);
        tax = 空なら空文字(tax);
    }

    private static String 空なら空文字(String 値) {
        return 値 == null ? "" : 値;
    }
}
