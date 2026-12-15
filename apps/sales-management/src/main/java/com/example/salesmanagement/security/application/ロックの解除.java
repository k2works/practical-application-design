package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.ログインIDの一覧;
import com.example.salesmanagement.security.domain.ロックの規則;
import com.example.salesmanagement.security.domain.利用者管理リポジトリ;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ロックされた利用者を、時間が過ぎる前に専務が戻す（US-22）。
 */
@Service
public class ロックの解除 {

    private final 利用者管理リポジトリ 利用者一覧;
    private final ロックの規則 規則;
    private final Clock 時計;
    private final 監査の記録 監査;

    public ロックの解除(利用者管理リポジトリ 利用者一覧, ロックの規則 規則, Clock 時計, 監査の記録 監査) {
        this.利用者一覧 = 利用者一覧;
        this.規則 = 規則;
        this.時計 = 時計;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public ログインIDの一覧 ロックした利用者() {
        return 利用者一覧.ロックした利用者(LocalDateTime.now(時計).minus(規則.ロックする時間()));
    }

    @Transactional
    public void 解除する(ログインID ログインID) {
        利用者一覧.ロックを解除する(ログインID);
        監査.記録する(監査操作.更新, new 記録の対象("利用者マスタ", ログインID.値()), "ロックの解除");
    }
}
