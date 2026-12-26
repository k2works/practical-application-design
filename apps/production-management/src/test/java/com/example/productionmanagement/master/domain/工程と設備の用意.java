package com.example.productionmanagement.master.domain;

/** テストで使う、有効な工程と設備。 */
public final class 工程と設備の用意 {

    private static final 場所コード 場所 = new 場所コード("MF-PRESS");

    private 工程と設備の用意() {
    }

    public static 工程 工程(工程コード コード, String 名称) {
        return 工程.新しく作る(コード, new 工程の内容(名称, 1, 場所));
    }

    public static 設備 設備(String コード, 工程コード 工程) {
        return 設備.新しく作る(new 設備コード(コード), new 設備の内容(コード + " 号機", 工程, false));
    }

    public static 設備 無効な設備(String コード, 工程コード 工程) {
        return new 設備(new 設備コード(コード), 設備(コード, 工程).内容(), new 利用の状態(true, 2));
    }
}
