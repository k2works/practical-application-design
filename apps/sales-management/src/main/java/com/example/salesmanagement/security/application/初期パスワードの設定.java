package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.パスワードの暗号化;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.ログインIDの一覧;
import com.example.salesmanagement.security.domain.初期パスワード;
import com.example.salesmanagement.security.domain.利用者リポジトリ;
import java.util.Optional;
import java.util.function.Function;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 初期パスワードの設定。
 */
@Service
public class 初期パスワードの設定 {

    private final 利用者リポジトリ 利用者;
    private final パスワードの暗号化 暗号化;

    public 初期パスワードの設定(利用者リポジトリ 利用者, パスワードの暗号化 暗号化) {
        this.利用者 = 利用者;
        this.暗号化 = 暗号化;
    }

    /**
     * 未設定の利用者に、渡された初期パスワードを設定する。
     *
     * @return 値が渡されず、未設定のままの利用者
     */
    @Transactional
    public ログインIDの一覧 設定する(Function<ログインID, Optional<初期パスワード>> 渡された値) {
        for (ログインID ログインID : 利用者.パスワード未設定の利用者()) {
            渡された値.apply(ログインID)
                    .ifPresent(パスワード -> 利用者.パスワードのハッシュを残す(ログインID, 暗号化.暗号化する(パスワード)));
        }
        return 利用者.パスワード未設定の利用者();
    }
}
