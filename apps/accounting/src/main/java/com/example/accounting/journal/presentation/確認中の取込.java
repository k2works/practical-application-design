package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.取込種別;
import java.io.Serializable;

/** 内容を確かめて、取り込むのを待っているファイル。画面のセッションに持つ。 */
record 確認中の取込(取込種別 種別, String ファイル名, byte[] 内容) implements Serializable {

    確認中の取込 {
        内容 = 内容.clone();
    }

    @Override
    public byte[] 内容() {
        return 内容.clone();
    }
}
