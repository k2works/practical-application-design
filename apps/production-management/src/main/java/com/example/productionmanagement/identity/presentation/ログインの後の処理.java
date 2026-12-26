package com.example.productionmanagement.identity.presentation;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

/** ログインした端末に期限を付けてから、開こうとしていた画面へ移す。 */
class ログインの後の処理 extends SavedRequestAwareAuthenticationSuccessHandler {

    private final 共用端末の期限 期限;

    ログインの後の処理(共用端末の期限 期限) {
        super();
        this.期限 = 期限;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest 要求, HttpServletResponse 応答, Authentication ログイン中) throws ServletException, IOException {
        if (認証の情報.共用端末である(ログイン中)) {
            期限.始める(要求.getSession());
        }
        super.onAuthenticationSuccess(要求, 応答, ログイン中);
    }
}
