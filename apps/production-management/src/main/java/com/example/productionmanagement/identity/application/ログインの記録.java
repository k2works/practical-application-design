package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.入力されたログインID;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.監査記録;
import com.example.productionmanagement.identity.domain.監査記録リポジトリ;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ログインの成否を監査ログに残す。 */
@Service
public class ログインの記録 {

    private final 利用者の照会 照会;
    private final 監査記録リポジトリ 保管庫;
    private final Clock 時計;

    public ログインの記録(利用者の照会 照会, 監査記録リポジトリ 保管庫, Clock 時計) {
        this.照会 = 照会;
        this.保管庫 = 保管庫;
        this.時計 = 時計;
    }

    @Transactional
    public void 成功した(String 入力) {
        保管庫.記録する(監査記録.ログインに成功(new 入力されたログインID(入力), LocalDateTime.now(時計)));
    }

    @Transactional
    public void 失敗した(String 入力) {
        String 理由 = 照会.利用者を探す(入力).map(利用者::ログインに失敗した理由).orElse("利用者がいない");
        保管庫.記録する(監査記録.ログインに失敗(new 入力されたログインID(入力), LocalDateTime.now(時計), 理由));
    }
}
