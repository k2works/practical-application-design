package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.shared.監視の記録;
import com.example.productionmanagement.shared.監視の出来事;
import com.example.productionmanagement.identity.application.業務の監査;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;

/** 権限のない要求を、監査ログに残してから断る。 */
@Component
class 拒否の受け付け implements AccessDeniedHandler {

    private final AccessDeniedHandler 断る画面 = new AccessDeniedHandlerImpl();
    private final 業務の監査 監査;
    private final 監視の記録 監視;

    拒否の受け付け(業務の監査 監査, 監視の記録 監視) {
        this.監査 = 監査;
        this.監視 = 監視;
    }

    @Override
    public void handle(HttpServletRequest 要求, HttpServletResponse 応答, AccessDeniedException 理由)
            throws IOException, ServletException {
        // 画面の期限切れは、権限の問題ではないので残さない。
        if (!(理由 instanceof CsrfException)) {
            // クエリには業務の値が入りうるので、書かない。
            監視.残す(監視の出来事.ACCESS_DENIED);
            監査.拒否した(要求.getMethod() + " " + 要求.getRequestURI());
        }
        断る画面.handle(要求, 応答, 理由);
    }
}
