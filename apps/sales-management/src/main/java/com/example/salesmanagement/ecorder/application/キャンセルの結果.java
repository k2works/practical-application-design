package com.example.salesmanagement.ecorder.application;

/** EC のキャンセルをどう扱ったか。受信口は、この表記を EC に返す。 */
public enum キャンセルの結果 {
    キャンセル済み("cancelled"),
    すでにキャンセル("already-cancelled"),
    注文なし("not-found"),
    出荷済のため人が対応("shipped");

    private final String 表記;

    キャンセルの結果(String 表記) {
        this.表記 = 表記;
    }

    public String コード() {
        return 表記;
    }
}
