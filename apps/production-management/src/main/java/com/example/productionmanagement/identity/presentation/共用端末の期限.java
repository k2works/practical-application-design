package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.domain.共用端末の決まり;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.web.filter.OncePerRequestFilter;

/** 共用端末のセッションに期限を持たせ、期限を過ぎたら、認証を読む前に捨てる。その後は、ログインしていない要求と同じになる。 */
class 共用端末の期限 extends OncePerRequestFilter {

    private static final String 期限の名前 = 共用端末の期限.class.getName();

    private final 共用端末の決まり 決まり;
    private final Clock 時計;

    共用端末の期限(共用端末の決まり 決まり, Clock 時計) {
        this.決まり = 決まり;
        this.時計 = 時計;
    }

    /** 無操作の長さでは切れないようにし、期限だけで切る。 */
    void 始める(HttpSession 端末) {
        LocalDateTime 今 = LocalDateTime.now(時計);
        決まり.期限(今).ifPresent(期限 -> {
            端末.setAttribute(期限の名前, 期限);
            端末.setMaxInactiveInterval((int) Duration.between(今, 期限).toSeconds());
        });
    }

    @Override
    protected void doFilterInternal(HttpServletRequest 要求, HttpServletResponse 応答, FilterChain 続き)
            throws ServletException, IOException {
        Optional.ofNullable(要求.getSession(false)).filter(this::過ぎた).ifPresent(HttpSession::invalidate);
        続き.doFilter(要求, 応答);
    }

    private boolean 過ぎた(HttpSession 端末) {
        return 端末.getAttribute(期限の名前) instanceof LocalDateTime 期限 && !LocalDateTime.now(時計).isBefore(期限);
    }
}
