package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.入力の文字列;
import org.jmolecules.ddd.annotation.ValueObject;

/** 材質。 */
@ValueObject
public record 材質(String 値) {

    private static final int 最大の文字数 = 50;

    public 材質 {
        値 = new 入力の文字列("材質", 値).必須().以内(最大の文字数).値();
    }
}
