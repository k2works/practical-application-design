package com.example.accounting.security.datasource;

import com.example.accounting.security.domain.パスワードの暗号化;
import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.パスワード;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * パスワードの暗号化（bcrypt）。
 */
@Component
public class パスワードの暗号化の実装 implements パスワードの暗号化 {

    /** 方式の名前をハッシュの先頭に残し、後で方式を変えられるようにする。 */
    private final PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    @Override
    public パスワードハッシュ 暗号化する(パスワード パスワード) {
        return new パスワードハッシュ(encoder.encode(パスワード.値()));
    }

    @Override
    public boolean 一致する(String 値, パスワードハッシュ ハッシュ) {
        return encoder.matches(値, ハッシュ.値());
    }
}
