package com.example.productionmanagement.identity.presentation;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/** 仮のパスワードの利用者を、設定するまでパスワードの画面へ移す（NFR-S-03）。 */
class 仮のパスワードの案内 extends OncePerRequestFilter {

    static final String パスワードのパス = "/password";

    private static final PathPatternRequestMatcher.Builder パス = PathPatternRequestMatcher.withDefaults();
    private static final RequestMatcher 使える画面 = new OrRequestMatcher(
            パス.matcher(パスワードのパス), パス.matcher("/login"), パス.matcher("/css/**"), パス.matcher("/actuator/health"));
    private static final RequestMatcher API = パス.matcher("/api/**");

    @Override
    protected void doFilterInternal(HttpServletRequest 要求, HttpServletResponse 応答, FilterChain 続き)
            throws ServletException, IOException {
        if (使える画面.matches(要求)
                || !認証の情報.仮のパスワードである(SecurityContextHolder.getContext().getAuthentication())) {
            続き.doFilter(要求, 応答);
            return;
        }
        if (API.matches(要求)) {
            応答.sendError(HttpStatus.FORBIDDEN.value());
            return;
        }
        応答.sendRedirect(要求.getContextPath() + パスワードのパス);
    }
}
