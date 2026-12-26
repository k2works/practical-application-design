package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.パスワードの暗号化;
import com.example.productionmanagement.identity.domain.パスワードの申し込み;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者リポジトリ;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 本人が、いまのパスワードを確かめたうえで、新しいパスワードを設定する。 */
@Service
public class パスワードの変更 {

    private final ログインの制限 制限;
    private final 利用者リポジトリ 保管庫;
    private final パスワードの暗号化 暗号化;
    private final 業務の監査 監査;

    public パスワードの変更(ログインの制限 制限, 利用者リポジトリ 保管庫, パスワードの暗号化 暗号化, 業務の監査 監査) {
        this.制限 = 制限;
        this.保管庫 = 保管庫;
        this.暗号化 = 暗号化;
        this.監査 = 監査;
    }

    /** いまのパスワードの間違いもロックの回数に数えるので、断るときも、数えた回数は残す。 */
    @Transactional(noRollbackFor = 業務ルール違反.class)
    public void 変更する(String ログインID, パスワードの申し込み 申し込み) {
        利用者 利用者 = 制限.ログインできる利用者(ログインID)
                .orElseThrow(() -> new 業務ルール違反("いまはパスワードを変えられません。しばらくしてから、ログインし直してください"));
        if (!暗号化.一致する(申し込み.現在(), 利用者.ハッシュ())) {
            制限.失敗した(ログインID);
            throw new 業務ルール違反("いまのパスワードが違います");
        }
        パスワード 新しい値 = 申し込み.新しいパスワード(利用者.ログインID());
        保管庫.パスワードを残す(利用者.ログインID(), 暗号化.暗号化する(新しい値));
        監査.パスワードを設定した(利用者.ログインID());
    }
}
