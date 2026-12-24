package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.stock.domain.期限通知リポジトリ;
import com.example.salesmanagement.stock.domain.通知の一覧;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

/**
 * 期限の通知の照会と既読（US-35）。既読は、いま操作している利用者の分だけを追記する。
 */
@Service
public class 期限の通知の照会 {

    private final 期限通知リポジトリ 通知;
    private final 操作者の提供 操作者;
    private final Clock 時計;

    public 期限の通知の照会(期限通知リポジトリ 通知, 操作者の提供 操作者, Clock 時計) {
        this.通知 = 通知;
        this.操作者 = 操作者;
        this.時計 = 時計;
    }

    public 通知の一覧 一覧() {
        return 通知.通知を探す(操作者.ログインID());
    }

    /** 通知を既読にする。すでに既読か、通知が無ければ false（何度押しても 1 件）。 */
    public boolean 既読にする(long 通知ID) {
        return 通知.既読にする(通知ID, 操作者.ログインID());
    }

    public LocalDate 今日() {
        return LocalDate.now(時計);
    }
}
