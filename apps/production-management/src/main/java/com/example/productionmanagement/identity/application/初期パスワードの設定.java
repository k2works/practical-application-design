package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.パスワードの暗号化;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** パスワードが未設定の利用者に、初期パスワードを設定する。 */
@Service
public class 初期パスワードの設定 {

    private final 利用者リポジトリ 保管庫;
    private final パスワードの暗号化 暗号化;

    public 初期パスワードの設定(利用者リポジトリ 保管庫, パスワードの暗号化 暗号化) {
        this.保管庫 = 保管庫;
        this.暗号化 = 暗号化;
    }

    @Transactional(readOnly = true)
    public boolean 未設定である(ログインID ログインID) {
        return 保管庫.利用者を探す(ログインID).filter(利用者::パスワードが未設定である).isPresent();
    }

    @Transactional
    public void 設定する(ログインID ログインID, パスワード パスワード, boolean 仮である) {
        保管庫.初期パスワードを残す(ログインID, 暗号化.暗号化する(パスワード), 仮である);
    }
}
