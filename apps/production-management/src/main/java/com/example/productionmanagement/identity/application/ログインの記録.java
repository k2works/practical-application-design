package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.入力されたログインID;
import com.example.productionmanagement.identity.domain.監査記録;
import com.example.productionmanagement.identity.domain.監査記録リポジトリ;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

/** ログインの成否を監査ログに残す。 */
@Service
public class ログインの記録 {

    private final 監査記録リポジトリ 保管庫;
    private final Clock 時計;

    public ログインの記録(監査記録リポジトリ 保管庫, Clock 時計) {
        this.保管庫 = 保管庫;
        this.時計 = 時計;
    }

    public void 成功した(String 入力) {
        保管庫.記録する(監査記録.ログインに成功(new 入力されたログインID(入力), LocalDateTime.now(時計)));
    }

    public void 失敗した(String 入力, String 理由) {
        保管庫.記録する(監査記録.ログインに失敗(new 入力されたログインID(入力), LocalDateTime.now(時計), 理由));
    }
}
