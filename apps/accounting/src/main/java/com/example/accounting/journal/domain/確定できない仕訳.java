package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;

/**
 * 確定できない仕訳。
 * 確定の条件を満たさない理由を、すべて持つ。
 */
public class 確定できない仕訳 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    private final 判定結果 判定;

    public 確定できない仕訳(判定結果 判定) {
        super(String.join("", 判定.理由()));
        this.判定 = 判定;
    }

    public 判定結果 満たさない条件() {
        return 判定;
    }
}
