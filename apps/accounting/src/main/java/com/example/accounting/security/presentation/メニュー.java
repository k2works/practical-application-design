package com.example.accounting.security.presentation;

import com.example.accounting.security.domain.利用者;
import com.example.accounting.shared.操作;
import java.util.List;
import java.util.stream.Stream;

/**
 * メニュー。
 * 画面の名前と住所、開くために必要な操作。並び順の最初に使えるものを、最初の画面にする。
 */
enum メニュー {
    仕訳入力("/journals/new", 操作.仕訳の記帳),
    試算表("/trial-balance", 操作.試算表の照会),
    勘定科目("/accounts", 操作.勘定科目の照会),
    会計期間("/fiscal-periods", 操作.会計期間の照会),
    利用者("/users", 操作.利用者の管理);

    private final String パス;
    private final 操作 必要な操作;

    メニュー(String パス, 操作 必要な操作) {
        this.パス = パス;
        this.必要な操作 = 必要な操作;
    }

    static List<メニュー> 使える画面(利用者 利用者) {
        return Stream.of(values()).filter(画面 -> 利用者.許す(画面.必要な操作)).toList();
    }

    public String 住所() {
        return パス;
    }
}
