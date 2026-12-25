package com.example.accounting.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 月度。
 * 会計年度の何か月目か。開始の月が 1。
 */
@ValueObject
public record 月度(int 値) {

    public static final int 一年の月数 = 12;

    public 月度 {
        if (値 < 1 || 値 > 一年の月数) {
            throw new 業務ルール違反("月度は 1〜12 にしてください。");
        }
    }
}
