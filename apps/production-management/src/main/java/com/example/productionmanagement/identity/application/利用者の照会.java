package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者リポジトリ;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 利用者の照会。 */
@Service
public class 利用者の照会 {

    private final 利用者リポジトリ 保管庫;

    public 利用者の照会(利用者リポジトリ 保管庫) {
        this.保管庫 = 保管庫;
    }

    /** 画面に入力された値で探す。形式に合わない値の利用者はいない。 */
    @Transactional(readOnly = true)
    public Optional<利用者> 利用者を探す(String 入力) {
        return Optional.of(入力).filter(ログインID::形式に合う).map(ログインID::new).flatMap(保管庫::利用者を探す);
    }
}
