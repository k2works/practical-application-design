package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.パスワードの暗号化;
import com.example.salesmanagement.security.domain.パスワードハッシュ;
import com.example.salesmanagement.security.domain.パスワード;
import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * パスワードの暗号化（bcrypt）。
 */
@MustSee(topic = MustSee.題材.認証, description = "保存するのはハッシュだけ。方式の名前を先頭に残し、後で方式を変えられる。")
@Component
public class パスワードの暗号化の実装 implements パスワードの暗号化 {

    /** 方式の名前をハッシュの先頭に残し、後で方式を変えられるようにする。 */
    private final PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    @Override
    public パスワードハッシュ 暗号化する(パスワード パスワード) {
        return new パスワードハッシュ(encoder.encode(パスワード.値()));
    }

    @Override
    public boolean 一致する(パスワード パスワード, パスワードハッシュ ハッシュ) {
        return encoder.matches(パスワード.値(), ハッシュ.値());
    }
}
