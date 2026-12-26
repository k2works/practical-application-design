package com.example.accounting.security.presentation;

import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.利用者;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * 認証された利用者。
 * 照合したハッシュを、認証の後まで持つ。照合の後にパスワードが変わったら、次の操作で切れるようにする。
 */
record 認証された利用者(String ログインID, String 照合したハッシュの値) implements UserDetails {

    認証された利用者(利用者 利用者) {
        this(利用者.ログインID().値(), 利用者.ハッシュ().値());
    }

    パスワードハッシュ 照合したハッシュ() {
        return new パスワードハッシュ(照合したハッシュの値);
    }

    /** 権限は持たせない。役割は操作のたびに読む（ADR-013）。 */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return 照合したハッシュの値;
    }

    @Override
    public String getUsername() {
        return ログインID;
    }

    @Override
    public String toString() {
        return ログインID;
    }
}
