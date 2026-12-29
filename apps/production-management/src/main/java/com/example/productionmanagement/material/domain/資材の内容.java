package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.入力の文字列;
import org.jmolecules.ddd.annotation.ValueObject;

/** 利用者が決める、資材の内容。 */
@ValueObject
public record 資材の内容(String 名称, 資材区分 区分, 単位 単位, 調達条件 調達) {

    public 資材の内容 {
        名称 = new 入力の文字列("資材名", 名称).必須().以内(100).値();
    }
}
