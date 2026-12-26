package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.利用者の内容;
import com.example.productionmanagement.identity.domain.利用者台帳;
import com.example.productionmanagement.identity.domain.監査操作;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 管理者が利用者を登録する（US-37）。 */
@Service
public class 利用者の登録 {

    private final 利用者台帳 台帳;
    private final 仮のパスワードの発行 発行;
    private final 業務の監査 監査;

    public 利用者の登録(利用者台帳 台帳, 仮のパスワードの発行 発行, 業務の監査 監査) {
        this.台帳 = 台帳;
        this.発行 = 発行;
        this.監査 = 監査;
    }

    /** 本人に渡すパスワードを返す。保存するのはハッシュだけなので、後からは分からない。 */
    @Transactional
    public パスワード 登録する(ログインID ログインID, 利用者の内容 内容) {
        内容.確かめる();
        台帳.すべての部門().選ぶ(内容.部門());
        渡すパスワード 渡す値 = 発行.発行する();
        if (!台帳.登録する(ログインID, 内容, 渡す値.ハッシュ())) {
            throw new 登録済み("このログイン ID は、すでに使われています。停止した利用者の ID も使えません");
        }
        監査.利用者を操作した(ログインID, 監査操作.登録, "役割：" + 内容.役割().表示());
        return 渡す値.値();
    }
}
