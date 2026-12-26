package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.application.利用者の照会;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** 停止、役割の変更、パスワードの設定の前にログインした端末を、ログインしていない端末と同じに扱う。 */
class 古いログインの遮断 extends OncePerRequestFilter {

    private final 利用者の照会 照会;

    古いログインの遮断(利用者の照会 照会) {
        this.照会 = 照会;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest 要求, HttpServletResponse 応答, FilterChain 続き)
            throws ServletException, IOException {
        Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .map(Authentication::getPrincipal)
                .filter(ログイン中の利用者.class::isInstance).map(ログイン中の利用者.class::cast)
                .filter(利用者 -> !照会.ログインを続けられる(利用者.getUsername(), 利用者.ログインの版()))
                .ifPresent(_ -> 切る(要求));
        続き.doFilter(要求, 応答);
    }

    private static void 切る(HttpServletRequest 要求) {
        Optional.ofNullable(要求.getSession(false)).ifPresent(HttpSession::invalidate);
        SecurityContextHolder.clearContext();
    }
}
