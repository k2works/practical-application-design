package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 取込ファイルを確かめた結果。誤りが 1 件でもあれば、1 件も取り込まない。 */
@ValueObject
public record 取込の検証結果(取込の伝票一覧 伝票, 取込の誤り一覧 誤り) {

    public boolean 取り込める() {
        return 誤り.ない();
    }
}
