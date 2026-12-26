package com.example.accounting.security.presentation;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * ログインの上限。
 * 操作を続けていても、ログインから決めた時間で切る（NFR-S-05）。無操作の時間切れは、サーブレットの設定が行う。
 */
class ログインの上限 extends OncePerRequestFilter {

    private static final String ログイン日時 = ログインの上限.class.getName() + ".at";

    private final Duration 長さ;
    private final Clock clock;

    ログインの上限(Duration 長さ, Clock clock) {
        super();
        this.長さ = 長さ;
        this.clock = clock;
    }

    void ログインを覚える(HttpSession session) {
        session.setAttribute(ログイン日時, clock.instant());
    }

    /** 切った後は、ログインしていない要求として扱う。 */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Optional.ofNullable(request.getSession(false)).filter(this::上限を過ぎた).ifPresent(HttpSession::invalidate);
        chain.doFilter(request, response);
    }

    private boolean 上限を過ぎた(HttpSession session) {
        return session.getAttribute(ログイン日時) instanceof Instant 日時 && !clock.instant().isBefore(日時.plus(長さ));
    }
}
