package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.入力の文字列;
import org.jmolecules.ddd.annotation.ValueObject;

/** 納品先の名称と、出荷から納品までの日数。日数は、決まっていなければ null。 */
@ValueObject
public record 納品先の内容(String 名称, 日数 リードタイム) {

    private static final int 最大の文字数 = 100;

    public 納品先の内容 {
        名称 = new 入力の文字列("納品先名", 名称).必須().以内(最大の文字数).値();
    }
}
