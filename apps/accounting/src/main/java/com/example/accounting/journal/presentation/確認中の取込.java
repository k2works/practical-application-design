package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.取込種別;
import java.io.Serializable;

/** 内容を確かめて、取り込むのを待っているファイル。画面のセッションに持つ。 */
final class 確認中の取込 implements Serializable {

    private static final long serialVersionUID = 1L;

    private final 取込種別 データの種類;
    private final String 名前;
    private final byte[] バイト列;

    確認中の取込(取込種別 データの種類, String 名前, byte[] バイト列) {
        this.データの種類 = データの種類;
        this.名前 = 名前;
        this.バイト列 = バイト列.clone();
    }

    取込種別 種別() {
        return データの種類;
    }

    String ファイル名() {
        return 名前;
    }

    byte[] 内容() {
        return バイト列.clone();
    }
}
