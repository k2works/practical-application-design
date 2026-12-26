package com.example.productionmanagement.identity.domain;

import com.example.productionmanagement.shared.入力の文字列;
import org.jmolecules.ddd.annotation.ValueObject;

/** 利用者の氏名。共用端末の利用者は「製造課共用」のように、使う場所を書く。 */
@ValueObject
public record 利用者名(String 値) {

    private static final int 最大の文字数 = 100;

    public 利用者名 {
        値 = new 入力の文字列("氏名", 値).必須().以内(最大の文字数).値();
    }
}
