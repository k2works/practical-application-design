package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.パスワードの暗号化;
import com.example.productionmanagement.identity.domain.パスワードの申し込み;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者リポジトリ;
import com.example.productionmanagement.identity.domain.監査操作;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 本人が、いまのパスワードを確かめたうえで、新しいパスワードを設定する。 */
@Service
public class パスワードの変更 {

    private final いまのパスワードの確認 確認;
    private final 利用者リポジトリ 保管庫;
    private final パスワードの暗号化 暗号化;
    private final 業務の監査 監査;

    public パスワードの変更(いまのパスワードの確認 確認, 利用者リポジトリ 保管庫, パスワードの暗号化 暗号化, 業務の監査 監査) {
        this.確認 = 確認;
        this.保管庫 = 保管庫;
        this.暗号化 = 暗号化;
        this.監査 = 監査;
    }

    /** 確認で断るときも、数えた失敗の回数は残す。 */
    @Transactional(noRollbackFor = 業務ルール違反.class)
    public void 変更する(String ログインID, パスワードの申し込み 申し込み) {
        利用者 利用者 = 確認.確かめる(ログインID, 申し込み.現在());
        パスワード 新しい値 = 申し込み.新しいパスワード(利用者.ログインID());
        保管庫.パスワードを残す(利用者.ログインID(), 暗号化.暗号化する(新しい値));
        監査.利用者を操作した(利用者.ログインID(), 監査操作.更新, "パスワードを設定");
    }
}
