package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.入力の文字列;
import org.jmolecules.ddd.annotation.ValueObject;

/** 設備の名称、属する工程、段取の有無。段取のある設備では、完了のときに段取時間を入力する。 */
@ValueObject
public record 設備の内容(String 名称, 工程コード 工程, boolean 段取あり) {

    private static final int 最大の文字数 = 100;

    public 設備の内容 {
        名称 = new 入力の文字列("設備名", 名称).必須().以内(最大の文字数).値();
    }
}
