package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 資材の調達の条件。調達日数は、発注してから届くまでの日数。 */
@ValueObject
public record 調達条件(int 調達日数, String 仕入先名) {

    private static final int 最長の日数 = 365;

    public 調達条件 {
        if (調達日数 < 0 || 調達日数 > 最長の日数) {
            throw new 業務ルール違反("調達日数は 0 から 365 までで入力してください");
        }
        仕入先名 = new 入力の文字列("仕入先", 仕入先名).必須().以内(100).値();
    }
}
