package com.example.accounting.security.presentation;

import com.example.accounting.security.domain.登録利用者;

/**
 * 利用者の表示。
 */
record 利用者の表示(String loginId, String name, String contact, String role, String status, boolean active) {

    static 利用者の表示 利用者から作る(登録利用者 利用者) {
        return new 利用者の表示(
                利用者.情報().ログインID().値(), 利用者.情報().氏名(), 利用者.情報().連絡先().orElse(""),
                利用者.情報().役割().名称(), 状態の名前(利用者), 利用者.状態().有効である());
    }

    private static String 状態の名前(登録利用者 利用者) {
        if (!利用者.状態().有効である()) {
            return "無効";
        }
        return 利用者.状態().初回設定済() ? "有効" : "初回の設定待ち";
    }
}
