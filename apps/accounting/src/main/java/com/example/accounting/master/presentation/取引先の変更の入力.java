package com.example.accounting.master.presentation;

/**
 * 取引先の変更の入力。
 * 開いたときの版を持ち、ほかの人の更新を上書きしないようにする。
 */
public record 取引先の変更の入力(String name, String kind, String registration, int version) {

    public 取引先の変更の入力 {
        name = 空なら空文字(name);
        kind = 空なら空文字(kind);
        registration = 空なら空文字(registration);
    }

    private static String 空なら空文字(String 値) {
        return 値 == null ? "" : 値;
    }
}
