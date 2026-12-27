package com.example.accounting.security.application;

import com.example.accounting.security.domain.パスワードの暗号化;
import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.利用者;
import com.example.accounting.security.domain.利用者の台帳;
import com.example.accounting.security.domain.利用者リポジトリ;
import com.example.accounting.security.domain.本人のパスワード;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 初回のパスワードの設定（US-24）。
 */
@Service
public class パスワードの設定 {

    private final 利用者リポジトリ 利用者の記録;
    private final 利用者の台帳 台帳;
    private final パスワードの暗号化 暗号化;
    private final 監査ログ 監査;

    public パスワードの設定(利用者リポジトリ 利用者の記録, 利用者の台帳 台帳, パスワードの暗号化 暗号化, 監査ログ 監査) {
        this.利用者の記録 = 利用者の記録;
        this.台帳 = 台帳;
        this.暗号化 = 暗号化;
        this.監査 = 監査;
    }

    /** 仮のパスワードの人だけが決められる。設定済みの人のパスワードは、この入口では変えられない。 */
    @Transactional
    public パスワードハッシュ 決める(ログインID ログインID, String 値) {
        利用者 今 = 利用者の記録.変えるために探す(ログインID)
                .filter(利用者 -> 利用者.状態().有効である() && !利用者.状態().初回設定済())
                .orElseThrow(() -> new 業務ルール違反("パスワードは設定できません"));
        本人のパスワード 新しい = 本人のパスワード.決める(ログインID, 値);
        if (暗号化.一致する(値, 今.ハッシュ())) {
            throw new 業務ルール違反("仮のパスワードと同じパスワードは使えません");
        }
        return 残す(ログインID, 新しい);
    }

    /** 本人が決めたパスワードを残す。変更でも使う。 */
    パスワードハッシュ 残す(ログインID ログインID, 本人のパスワード 新しい) {
        パスワードハッシュ ハッシュ = 暗号化.暗号化する(新しい);
        台帳.本人のパスワードを残す(ログインID, ハッシュ);
        監査.残す(監査の記録.操作だけ(
                new 操作者(ログインID.値()), 監査操作.変更, new 監査の対象("利用者マスタ", ログインID.値())));
        return ハッシュ;
    }
}
