package com.example.accounting.security.presentation;

import com.example.accounting.security.application.操作の許可;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.利用者;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作を問わない;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.security.Principal;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * 操作の確認。
 * 入口が宣言した操作を、役割が許しているかを確かめる。画面には、使えるメニューと操作を渡す。
 */
@Component
public class 操作の確認 implements HandlerInterceptor {

    private final 操作の許可 許可;

    public 操作の確認(操作の許可 許可) {
        this.許可 = 許可;
    }

    /** 宣言のない入口は拒否する。画面の部品（スクリプト）と、誤りの画面は対象にしない。 */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (handler instanceof HandlerMethod 入口 && request.getDispatcherType() != DispatcherType.ERROR
                && !使える(入口, request)) {
            Optional.ofNullable(request.getUserPrincipal()).ifPresent(利用者 -> 許可.拒否を残す(
                    new ログインID(利用者.getName()), request.getMethod() + " " + request.getRequestURI()));
            throw new AccessDeniedException("この操作を行う権限がありません");
        }
        return true;
    }

    @Override
    public void postHandle(
            HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView 画面) {
        if (画面 != null && !String.valueOf(画面.getViewName()).startsWith("redirect:")) {
            今の利用者(request).ifPresent(利用者 -> 画面
                    .addObject("loginId", 利用者.ログインID().値())
                    .addObject("role", 利用者.役割().名称())
                    .addObject("menu", メニュー.使える画面(利用者))
                    .addObject("can", Stream.of(操作.values()).filter(利用者::許す)
                            .map(Enum::name).collect(Collectors.toSet())));
        }
    }

    private boolean 使える(HandlerMethod 入口, HttpServletRequest request) {
        if (入口.hasMethodAnnotation(操作を問わない.class)) {
            return true;
        }
        return Optional.ofNullable(入口.getMethodAnnotation(必要な操作.class))
                .flatMap(宣言 -> 今の利用者(request).filter(利用者 -> 利用者.許す(宣言.value())))
                .isPresent();
    }

    private Optional<利用者> 今の利用者(HttpServletRequest request) {
        return Optional.ofNullable(request.getUserPrincipal()).map(Principal::getName)
                .flatMap(名前 -> 許可.今の利用者(new ログインID(名前)));
    }
}
