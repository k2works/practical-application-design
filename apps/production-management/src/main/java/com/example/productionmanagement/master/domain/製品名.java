package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.入力の文字列;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品名。同じ名前の製品があってよく、区別は製品コードで行う。 */
@ValueObject
public record 製品名(String 値) {

    private static final int 最大の文字数 = 100;

    public 製品名 {
        値 = new 入力の文字列("製品名", 値).必須().以内(最大の文字数).値();
    }
}
