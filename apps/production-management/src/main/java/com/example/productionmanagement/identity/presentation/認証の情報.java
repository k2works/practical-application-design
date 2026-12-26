package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.役割;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** ログインの仕組みへ渡す利用者の情報。ログインしたときの印を、セッションに持たせる。 */
final class 認証の情報 {

    private static final String 仮のパスワード = "TEMPORARY_PASSWORD";
    private static final String 共用端末 = "SHARED_TERMINAL";
    private static final String 役割の接頭辞 = "ROLE_";

    private 認証の情報() {
    }

    static UserDetails 作る(利用者 利用者) {
        Stream<String> 印 = Stream.of(
                        Optional.of(仮のパスワード).filter(_ -> 利用者.パスワード().仮である()),
                        Optional.of(共用端末).filter(_ -> 利用者.内容().共用端末()))
                .flatMap(Optional::stream);
        Stream<String> 役割 = 利用者.内容().役割().値().stream().map(一つ -> 役割の接頭辞 + 一つ.name());
        return new ログイン中の利用者(利用者.ログインID().値(), 利用者.パスワード().ハッシュ().値(),
                Stream.concat(印, 役割).map(SimpleGrantedAuthority::new).toList(), 利用者.版().ログイン());
    }

    static boolean 管理者である(Authentication ログイン中) {
        return 持つ(ログイン中, 役割の接頭辞 + 役割.管理者.name());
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
