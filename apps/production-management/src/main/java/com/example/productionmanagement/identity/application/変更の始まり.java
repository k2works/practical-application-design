package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者リポジトリ;
import com.example.productionmanagement.identity.domain.利用者台帳;
import com.example.productionmanagement.identity.domain.変えられない利用者;
import org.springframework.stereotype.Component;

/** 利用者を変える前に、順番を待ち、変えてよい利用者かを確かめる。呼ぶ側の取引の中で使う。 */
@Component
class 変更の始まり {

    private final 利用者台帳 台帳;
    private final 利用者リポジトリ 保管庫;
    private final 変えられない利用者 変えられない;

    変更の始まり(利用者台帳 台帳, 利用者リポジトリ 保管庫, 変えられない利用者 変えられない) {
        this.台帳 = 台帳;
        this.保管庫 = 保管庫;
        this.変えられない = 変えられない;
    }

    利用者 読む(ログインID ログインID) {
        変えられない.確かめる(ログインID);
        台帳.順番を待つ();
        return 保管庫.押さえて探す(ログインID).orElseThrow();
    }
}
