package com.example.salesmanagement.ecorder.application;

/** 受信した注文をどう扱ったか。受信口は、この表記を EC に返す。 */
public enum 取込の結果 {
    取込済("imported"),
    保留("held"),
    受信済み("already-received");

    private final String 表記;

    取込の結果(String 表記) {
        this.表記 = 表記;
    }

    public String コード() {
        return 表記;
    }
}
