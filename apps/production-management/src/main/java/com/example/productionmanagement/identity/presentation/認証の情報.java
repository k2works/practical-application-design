package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.domain.利用者;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

/** ログインの仕組みへ渡す利用者の情報。ログインしたときの印を、セッションに持たせる。 */
final class 認証の情報 {

    private static final String 仮のパスワード = "TEMPORARY_PASSWORD";
    private static final String 共用端末 = "SHARED_TERMINAL";

    private 認証の情報() {
    }

    static UserDetails 作る(利用者 利用者) {
        String[] 印 = Stream.of(
                        Optional.of(仮のパスワード).filter(_ -> 利用者.仮パスワード()),
                        Optional.of(共用端末).filter(_ -> 利用者.共用端末()))
                .flatMap(Optional::stream).toArray(String[]::new);
        return User.withUsername(利用者.ログインID().値()).password(利用者.ハッシュ().値()).authorities(印).build();
    }

    static boolean 仮のパスワードである(Authentication ログイン中) {
        return 持つ(ログイン中, 仮のパスワード);
    }

    static boolean 共用端末である(Authentication ログイン中) {
        return 持つ(ログイン中, 共用端末);
    }

    private static boolean 持つ(Authentication ログイン中, String 印) {
        return ログイン中 != null
                && ログイン中.getAuthorities().stream().anyMatch(権限 -> 印.equals(権限.getAuthority()));
    }
}
