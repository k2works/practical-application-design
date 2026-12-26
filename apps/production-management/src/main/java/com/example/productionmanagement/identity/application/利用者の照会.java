package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.ロックの決まり;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者リポジトリ;
import com.example.productionmanagement.identity.domain.利用者一覧;
import com.example.productionmanagement.identity.domain.利用者台帳;
import com.example.productionmanagement.identity.domain.部門一覧;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 利用者の照会。 */
@Service
public class 利用者の照会 {

    private final 利用者リポジトリ 保管庫;
    private final 利用者台帳 台帳;
    private final ロックの決まり 決まり;
    private final Clock 時計;

    public 利用者の照会(利用者リポジトリ 保管庫, 利用者台帳 台帳, ロックの決まり 決まり, Clock 時計) {
        this.保管庫 = 保管庫;
        this.台帳 = 台帳;
        this.決まり = 決まり;
        this.時計 = 時計;
    }

    /** 画面に入力された値で探す。形式に合わない値の利用者はいない。 */
    @Transactional(readOnly = true)
    public Optional<利用者> 利用者を探す(String 入力) {
        return ログインID.読む(入力).flatMap(保管庫::利用者を探す);
    }

    @Transactional(readOnly = true)
    public boolean ログインを続けられる(String 入力, int ログインしたときの版) {
        return ログインID.読む(入力).flatMap(保管庫::利用者を探す)
                .filter(利用者 -> 利用者.ログインを続けられる(ログインしたときの版)).isPresent();
    }

    public boolean ロック中である(利用者 利用者) {
        return 利用者.失敗().ロック中(決まり, LocalDateTime.now(時計));
    }

    @Transactional(readOnly = true)
    public 利用者一覧 すべての利用者() {
        return 台帳.すべての利用者();
    }

    @Transactional(readOnly = true)
    public 部門一覧 すべての部門() {
        return 台帳.すべての部門();
    }
}
