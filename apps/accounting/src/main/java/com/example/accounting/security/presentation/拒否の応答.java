package com.example.accounting.security.presentation;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * 拒否の応答。
 * ログインが切れてトークンが合わない拒否と、権限のない拒否を分けて返す。
 */
class 拒否の応答 implements AccessDeniedHandler {

    private static final String 権限なし =
            "{\"status\":403,\"code\":\"FORBIDDEN\",\"detail\":\"この操作を行う権限がありません。\"}";

    private final RequestMatcher 端末から呼ぶ入口 = PathPatternRequestMatcher.withDefaults().matcher("/api/**");
    private final String ログインし直す住所;

    拒否の応答(String ログインし直す住所) {
        this.ログインし直す住所 = ログインし直す住所;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException denied)
            throws IOException {
        応答を選ぶ(denied instanceof CsrfException, 端末から呼ぶ入口.matches(request))
                .返す(request, response);
    }

    /** API のトークンが合わないときは、端末が取り直して送り直せるように、本文のない 403 を返す。 */
    private 応答 応答を選ぶ(boolean トークンが合わない, boolean 端末から呼んだ) {
        if (トークンが合わない) {
            return 端末から呼んだ
                    ? (request, response) -> response.setStatus(HttpStatus.FORBIDDEN.value())
                    : (request, response) -> response.sendRedirect(request.getContextPath() + ログインし直す住所);
        }
        return 端末から呼んだ
                ? (request, response) -> 理由を返す(response)
                : (request, response) -> response.sendError(HttpStatus.FORBIDDEN.value());
    }

    private static void 理由を返す(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.getOutputStream().write(権限なし.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 拒否の返し方。
     */
    @FunctionalInterface
    private interface 応答 {

        void 返す(HttpServletRequest request, HttpServletResponse response) throws IOException;
    }
}
