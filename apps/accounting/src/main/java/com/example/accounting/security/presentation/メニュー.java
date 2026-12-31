package com.example.accounting.security.presentation;

import com.example.accounting.security.domain.利用者;
import com.example.accounting.shared.操作;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * メニュー。
 * 画面の名前と住所、開くために必要な操作。並び順の最初に使えるものを、最初の画面にする。
 * 仕訳一覧は、記帳できない役割では最初の画面にしない（照会の入口は帳簿にする）。
 */
enum メニュー {
    仕訳入力("仕訳入力", "/journals/new", 操作.仕訳の記帳),
    仕訳一覧("仕訳一覧", "/journals", 操作.仕訳の照会),
    取込("仕訳データ取込", "/imports", 操作.仕訳の記帳),
    試算表("試算表", "/trial-balance", 操作.試算表の照会),
    総勘定元帳("総勘定元帳", "/ledger", 操作.試算表の照会),
    財務諸表("財務諸表", "/financial-statements", 操作.試算表の照会),
    月次締め("月次締め", "/closing", 操作.締めの照会),
    勘定科目("勘定科目", "/accounts", 操作.勘定科目の照会),
    製品("製品", "/products", 操作.製品と取引先の照会),
    取引先("取引先", "/partners", 操作.製品と取引先の照会),
    会計期間("会計期間", "/fiscal-periods", 操作.会計期間の照会),
    期首残高("期首残高", "/opening-balance", 操作.仕訳の記帳),
    利用者と権限("利用者・権限", "/users", 操作.利用者の管理),
    監査ログ("監査ログ", "/audit-logs", 操作.監査ログの照会);

    private final String 画面の名前;
    private final String パス;
    private final 操作 必要な操作;

    メニュー(String 画面の名前, String パス, 操作 必要な操作) {
        this.画面の名前 = 画面の名前;
        this.パス = パス;
        this.必要な操作 = 必要な操作;
    }

    static List<メニュー> 使える画面(利用者 利用者) {
        return Stream.of(values()).filter(画面 -> 利用者.許す(画面.必要な操作)).toList();
    }

    static Optional<メニュー> 最初の画面(利用者 利用者) {
        return 使える画面(利用者).stream()
                .filter(画面 -> 画面 != 仕訳一覧 || 利用者.許す(操作.仕訳の記帳))
                .findFirst();
    }

    public String 表示名() {
        return 画面の名前;
    }

    public String 住所() {
        return パス;
    }
}
