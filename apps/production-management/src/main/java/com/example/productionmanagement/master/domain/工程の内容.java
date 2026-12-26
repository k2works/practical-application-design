package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程の名称、並べる順序、行う場所。順序が同じ工程は、工程コードの順に並ぶ。 */
@ValueObject
public record 工程の内容(String 名称, int 順序, 場所コード 場所) {

    private static final int 最大の文字数 = 100;
    private static final int 順序の上限 = 999;

    public 工程の内容 {
        名称 = new 入力の文字列("工程名", 名称).必須().以内(最大の文字数).値();
        if (順序 < 1 || 順序 > 順序の上限) {
            throw new 業務ルール違反("順序は、1〜999 の整数で入力してください");
        }
    }
}
