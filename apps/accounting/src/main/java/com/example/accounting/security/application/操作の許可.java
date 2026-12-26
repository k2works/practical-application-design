package com.example.accounting.security.application;

import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.利用者;
import com.example.accounting.security.domain.利用者リポジトリ;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の結果;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 操作の許可。
 * 役割と今の状態を確かめる窓口（ADR-013）。拒否した要求を監査に残す（US-25）。
 */
@Service
public class 操作の許可 {

    private final 利用者リポジトリ 利用者;
    private final 監査ログ 監査;

    public 操作の許可(利用者リポジトリ 利用者, 監査ログ 監査) {
        this.利用者 = 利用者;
        this.監査 = 監査;
    }

    /** 役割の変更と停止を次の操作から効かせるため、操作のたびに読む。 */
    public Optional<利用者> 今の利用者(ログインID ログインID) {
        return 利用者.利用者を探す(ログインID);
    }

    /** 残すのは要求の方式と住所だけにする。送られた内容は残さない。 */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void 拒否を残す(ログインID ログインID, String 要求) {
        監査.残す(監査の記録.対象なし(new 操作者(ログインID.値()), 監査操作.拒否, 監査の結果.失敗(要求)));
    }
}
