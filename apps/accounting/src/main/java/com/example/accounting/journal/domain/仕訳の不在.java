package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;

/**
 * 仕訳の不在。
 * 指定した仕訳が残っていない。
 */
public class 仕訳の不在 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 仕訳の不在() {
        super("仕訳が見つかりません。");
    }
}
