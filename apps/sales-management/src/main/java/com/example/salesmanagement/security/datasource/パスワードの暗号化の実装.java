package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.パスワードの暗号化;
import com.example.salesmanagement.security.domain.パスワードハッシュ;
import com.example.salesmanagement.security.domain.初期パスワード;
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
    public パスワードハッシュ 暗号化する(初期パスワード パスワード) {
        return new パスワードハッシュ(encoder.encode(パスワード.値()));
    }
}
