package com.example.productionmanagement.identity.presentation;

import java.util.Collection;
import java.util.Objects;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

/** ログインした利用者と、そのときのログインの版。 */
class ログイン中の利用者 extends User {

    private static final long serialVersionUID = 1L;

    private final int 版;

    ログイン中の利用者(String ログインID, String ハッシュ, Collection<? extends GrantedAuthority> 権限, int 版) {
        super(ログインID, ハッシュ, 権限);
        this.版 = 版;
    }

    int ログインの版() {
        return 版;
    }

    @Override
    public boolean equals(Object 相手) {
        return super.equals(相手) && 相手 instanceof ログイン中の利用者 利用者 && 利用者.版 == 版;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), 版);
    }
}
