package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.application.利用者の照会;
import com.example.productionmanagement.shared.担当者の欄;
import com.example.productionmanagement.shared.現場の端末;
import com.example.productionmanagement.shared.選べる人の一覧;
import jakarta.servlet.http.HttpSession;
import java.util.Objects;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** ログインの種類で、端末が共用かを見分ける。直前の担当者はセッションに持つので、ログアウトと終業の期限で消える。 */
@Component
class ログイン中の端末 implements 現場の端末 {

    private static final String 覚える名前 = ログイン中の端末.class.getName();

    private final 利用者の照会 照会;
    private final HttpSession セッション;

    ログイン中の端末(利用者の照会 照会, HttpSession セッション) {
        this.照会 = 照会;
        this.セッション = セッション;
    }

    @Override
    public 担当者の欄 担当者の欄(選べる人の一覧 人, String 入力) {
        return 共用のログイン()
                .map(ログイン中 -> 担当者の欄.共用端末(人, 部門(ログイン中), 入力.isEmpty() ? 直前の担当者() : 入力))
                .orElseGet(() -> 担当者の欄.個人のログイン(人, 入力));
    }

    @Override
    public void 担当者を覚える(String 担当者コード) {
        共用のログイン().ifPresent(_ -> セッション.setAttribute(覚える名前, 担当者コード));
    }

    private String 部門(Authentication ログイン中) {
        return 照会.利用者を探す(ログイン中.getName()).map(利用者 -> 利用者.内容().部門().値()).orElse("");
    }

    private String 直前の担当者() {
        return Objects.toString(セッション.getAttribute(覚える名前), "");
    }

    private static Optional<Authentication> 共用のログイン() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(認証の情報::共用端末である);
    }
}
