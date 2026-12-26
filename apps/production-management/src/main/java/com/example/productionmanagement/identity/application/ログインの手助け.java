package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.利用者台帳;
import com.example.productionmanagement.identity.domain.監査操作;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ログインできなくなった利用者を、管理者が助ける。 */
@Service
public class ログインの手助け {

    private final 変更の始まり 始まり;
    private final 利用者台帳 台帳;
    private final 仮のパスワードの発行 発行;
    private final 業務の監査 監査;

    public ログインの手助け(変更の始まり 始まり, 利用者台帳 台帳, 仮のパスワードの発行 発行, 業務の監査 監査) {
        this.始まり = 始まり;
        this.台帳 = 台帳;
        this.発行 = 発行;
        this.監査 = 監査;
    }

    @Transactional
    public void ロックを解く(ログインID ログインID) {
        始まり.読む(ログインID);
        台帳.ロックを解く(ログインID);
        監査.利用者を操作した(ログインID, 監査操作.更新, "ロックの解除");
    }

    /** 本人に渡すパスワードを返す。 */
    @Transactional
    public パスワード パスワードを渡し直す(ログインID ログインID) {
        始まり.読む(ログインID);
        渡すパスワード 渡す値 = 発行.発行する();
        台帳.パスワードを渡し直す(ログインID, 渡す値.ハッシュ());
        台帳.ログインを切る(ログインID);
        監査.利用者を操作した(ログインID, 監査操作.更新, "パスワードの再設定");
        return 渡す値.値();
    }
}
