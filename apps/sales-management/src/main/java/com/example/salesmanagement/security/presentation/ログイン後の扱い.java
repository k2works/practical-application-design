package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.利用者の照会;
import com.example.salesmanagement.security.domain.セッションの長さ;
import com.example.salesmanagement.security.domain.ログインID;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

/**
 * ログインに成功したら、役割に応じたセッションの時間を設定して先へ進む。行き先の既定は {@code /}。
 */
@Component
class ログイン後の扱い extends SavedRequestAwareAuthenticationSuccessHandler {

    private final 利用者の照会 照会;
    private final セッションの長さ 長さ;

    ログイン後の扱い(利用者の照会 照会, セッションの長さ 長さ) {
        this.照会 = 照会;
        this.長さ = 長さ;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest 要求, HttpServletResponse 応答, Authentication 認証)
            throws IOException, ServletException {
        照会.利用者を探す(new ログインID(認証.getName())).ifPresent(利用者 -> 要求.getSession()
                .setMaxInactiveInterval(Math.toIntExact(長さ.長さ(利用者.役割()).toSeconds())));
        super.onAuthenticationSuccess(要求, 応答, 認証);
    }
}
