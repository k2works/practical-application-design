package com.example.accounting.ledger.presentation;

/**
 * 元帳の画面の選択。指定しない欄は空にする。
 */
public record 元帳の入力(String account, String from, String to, String partner, String product) {

    public 元帳の入力 {
        account = 空にする(account);
        from = 空にする(from);
        to = 空にする(to);
        partner = 空にする(partner);
        product = 空にする(product);
    }

    private static String 空にする(String 値) {
        return 値 == null ? "" : 値;
    }
}
