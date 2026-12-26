package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.部門一覧;

/** 利用者の一覧と変更の画面に出す値。 */
public record 利用者の表示(
        String loginId, String name, String department, String roles, String status, boolean stopped, boolean shared) {

    static 利用者の表示 作る(利用者 利用者, 部門一覧 部門) {
        return new 利用者の表示(
                利用者.ログインID().値(), 利用者.内容().名前().値(), 部門.選ぶ(利用者.内容().部門()).部門名(),
                利用者.内容().役割().表示(), 利用者.状態().name(), 利用者.停止されている(), 利用者.内容().共用端末());
    }
}
