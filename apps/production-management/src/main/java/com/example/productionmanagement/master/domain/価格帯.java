package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.入力の文字列;
import org.jmolecules.ddd.annotation.ValueObject;

/** 価格帯。決めていないときは空。 */
@ValueObject
public record 価格帯(String 値) {

    private static final int 最大の文字数 = 50;

    public 価格帯 {
        値 = new 入力の文字列("価格帯", 値).以内(最大の文字数).値();
    }
}
