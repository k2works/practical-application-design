package com.example.productionmanagement.identity.datasource;

import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.パスワードの暗号化;
import com.example.productionmanagement.identity.domain.パスワードハッシュ;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** パスワードの暗号化。ログインの照合と同じ方式を使う。 */
@Component
public class パスワードの暗号化の実装 implements パスワードの暗号化 {

    private final PasswordEncoder 方式;

    public パスワードの暗号化の実装(PasswordEncoder 方式) {
        this.方式 = 方式;
    }

    @Override
    public パスワードハッシュ 暗号化する(パスワード パスワード) {
        return new パスワードハッシュ(方式.encode(パスワード.値()));
    }

    @Override
    public boolean 一致する(パスワード パスワード, パスワードハッシュ ハッシュ) {
        return 方式.matches(パスワード.値(), ハッシュ.値());
    }
}
