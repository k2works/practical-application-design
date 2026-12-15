package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.拒否の記録;
import com.example.salesmanagement.security.application.認可の照会;
import com.example.salesmanagement.security.domain.ログインID;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.Principal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.stereotype.Component;

/**
 * 権限のない要求を拒否する。初回のパスワードを設定していない利用者は、画面なら設定の画面へ移す。
 * それ以外の拒否は、監査ログに残す（US-25）。
 */
@Component
class 拒否の扱い implements AccessDeniedHandler {

    private final AccessDeniedHandler 拒否 = new AccessDeniedHandlerImpl();
    private final 認可の照会 認可;
    private final 拒否の記録 記録;

    拒否の扱い(認可の照会 認可, 拒否の記録 記録) {
        this.認可 = 認可;
        this.記録 = 記録;
    }

    @Override
    public void handle(HttpServletRequest 要求, HttpServletResponse 応答, AccessDeniedException 理由)
            throws IOException, jakarta.servlet.ServletException {
        Principal 利用者 = 要求.getUserPrincipal();
        boolean 画面の要求 = !要求.getRequestURI().startsWith(要求.getContextPath() + "/api/");
        if (利用者 != null && 画面の要求 && 認可.初回設定が必要か(new ログインID(利用者.getName()))) {
            応答.sendRedirect(要求.getContextPath() + "/password");
            return;
        }
        if (利用者 != null) {
            記録.記録する(利用者.getName(), 要求.getMethod(), 要求.getRequestURI());
        }
        拒否.handle(要求, 応答, 理由);
    }
}
