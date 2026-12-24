package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.shared.画面の件数;
import com.example.salesmanagement.stock.domain.期限通知リポジトリ;
import org.springframework.stereotype.Component;

/**
 * メニューの「期限の通知」に添える、未読の通知の数。
 */
@Component
public class 期限の未読件数 implements 画面の件数 {

    private static final String 画面のパス = "/stock/expiry-alerts";

    private final 期限通知リポジトリ 通知;

    public 期限の未読件数(期限通知リポジトリ 通知) {
        this.通知 = 通知;
    }

    @Override
    public String パス() {
        return 画面のパス;
    }

    @Override
    public int 件数(String ログインID) {
        return (int) Math.min(Integer.MAX_VALUE, 通知.未読の件数(ログインID));
    }
}
