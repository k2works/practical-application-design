package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.パスワード;
import com.example.salesmanagement.security.domain.パスワードの暗号化;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者;
import com.example.salesmanagement.security.domain.利用者リポジトリ;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 初回ログインで、利用者が自分のパスワードを決める。
 */
@Service
public class パスワードの設定 {

    private final 利用者リポジトリ 利用者一覧;
    private final パスワードの暗号化 暗号化;
    private final 監査の記録 監査;

    public パスワードの設定(利用者リポジトリ 利用者一覧, パスワードの暗号化 暗号化, 監査の記録 監査) {
        this.利用者一覧 = 利用者一覧;
        this.暗号化 = 暗号化;
        this.監査 = 監査;
    }

    /**
     * @throws IllegalArgumentException 初期パスワードと同じ値の場合
     */
    @Transactional
    public void 設定する(ログインID ログインID, パスワード 新しいパスワード) {
        利用者 利用者 = 利用者一覧.利用者を探す(ログインID).orElseThrow();
        if (暗号化.一致する(新しいパスワード, 利用者.ハッシュ())) {
            throw new IllegalArgumentException("初期パスワードと違うパスワードにしてください");
        }
        利用者一覧.パスワードを決めて残す(ログインID, 暗号化.暗号化する(新しいパスワード));
        監査.記録する(監査操作.更新, new 記録の対象("利用者マスタ", ログインID.値()), "パスワードの設定");
    }
}
