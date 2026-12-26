package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.入力の文字列;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客の名称と発注条件。区分、発注方式、納期の決め方は、組合せが決まっている。 */
@ValueObject
public record 顧客の内容(String 名称, 顧客区分 区分, 発注方式 方式, 納期条件 納期) {

    private static final int 最大の文字数 = 100;

    public 顧客の内容 {
        名称 = new 入力の文字列("顧客名", 名称).必須().以内(最大の文字数).値();
        区分.発注方式を確かめる(方式);
        方式.納期条件を確かめる(納期);
    }
}
