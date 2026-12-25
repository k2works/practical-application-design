package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;

/**
 * 仕訳の確定済み。
 * 確定した仕訳を、別の要求で確定しようとした。
 */
public class 仕訳の確定済み extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    private final String 番号の値;

    public 仕訳の確定済み(仕訳番号 番号) {
        super("この仕訳は、仕訳番号 " + 番号.値() + " で確定済みです。");
        this.番号の値 = 番号.値();
    }

    public String 付いている番号() {
        return 番号の値;
    }
}
