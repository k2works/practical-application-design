package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.パスワードの暗号化;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.変えられない利用者;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Component;

/** パスワードを変える前に、本人であることを確かめる。間違いは、ログインの失敗と同じに数える。 */
@Component
class いまのパスワードの確認 {

    private final ログインの制限 制限;
    private final パスワードの暗号化 暗号化;
    private final 変えられない利用者 変えられない;

    いまのパスワードの確認(ログインの制限 制限, パスワードの暗号化 暗号化, 変えられない利用者 変えられない) {
        this.制限 = 制限;
        this.暗号化 = 暗号化;
        this.変えられない = 変えられない;
    }

    利用者 確かめる(String ログインID, String いまの値) {
        利用者 利用者 = 制限.ログインできる利用者(ログインID)
                .orElseThrow(() -> new 業務ルール違反("いまはパスワードを変えられません。しばらくしてから、ログインし直してください"));
        変えられない.確かめる(利用者.ログインID());
        if (!暗号化.一致する(いまの値, 利用者.パスワード().ハッシュ())) {
            制限.失敗した(ログインID);
            throw new 業務ルール違反("いまのパスワードが違います");
        }
        return 利用者;
    }
}
