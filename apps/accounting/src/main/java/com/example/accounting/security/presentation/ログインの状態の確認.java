package com.example.accounting.security.presentation;

import com.example.accounting.security.application.操作の許可;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.利用者;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * ログインの状態の確認。
 * 無効にされた人とパスワードを作り直された人のログインを切り、仮のパスワードの人は設定の画面へ移す。
 */
@Component
public class ログインの状態の確認 implements HandlerInterceptor {

    private static final String 未設定の理由 =
            "{\"status\":403,\"code\":\"PASSWORD_NOT_SET\",\"detail\":\"パスワードを設定してください。\"}";

    private final 操作の許可 許可;

    public ログインの状態の確認(操作の許可 許可) {
        this.許可 = 許可;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (!(handler instanceof HandlerMethod 入口) || ログインの前後の画面(入口)) {
            return true;
        }
        Optional<利用者> 今 = Optional.ofNullable(request.getUserPrincipal()).map(Principal::getName)
                .flatMap(名前 -> 許可.今の利用者(new ログインID(名前)));
        if (今.filter(利用者 -> 切る(request, 利用者)).isPresent()) {
            切った後の応答(request, response);
            return false;
        }
        if (今.filter(利用者 -> !利用者.状態().初回設定済()).isPresent()) {
            設定を促す(request, response);
            return false;
        }
        return true;
    }

    private static boolean ログインの前後の画面(HandlerMethod 入口) {
        return ログイン画面.class.equals(入口.getBeanType()) || パスワード設定画面.class.equals(入口.getBeanType());
    }

    private static boolean 切る(HttpServletRequest request, 利用者 利用者) {
        HttpSession session = request.getSession(false);
        boolean 使えない = !利用者.状態().有効である()
                || session != null && ログインの覚え.古い(session, 利用者.ハッシュ());
        if (使えない && session != null) {
            session.invalidate();
        }
        return 使えない;
    }

    private static void 切った後の応答(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (端末から呼んだ(request)) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return;
        }
        response.sendRedirect(request.getContextPath() + "/login?expired");
    }

    private static void 設定を促す(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!端末から呼んだ(request)) {
            response.sendRedirect(request.getContextPath() + "/password");
            return;
        }
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(未設定の理由);
    }

    private static boolean 端末から呼んだ(HttpServletRequest request) {
        return request.getRequestURI().startsWith(request.getContextPath() + "/api/");
    }
}
