package com.example.accounting.closing.presentation;

import com.example.accounting.closing.application.締めの通知;
import com.example.accounting.closing.application.締めの通知の照会;
import com.example.accounting.shared.操作;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * すべての画面のヘッダーに、締めの通知を出す。締めの承認か申請ができる利用者だけに出す。
 * 使える操作は、認可の確認が画面に渡した一覧（can）で判断する。
 */
@Component
public class 通知の印 implements HandlerInterceptor {

    private final 締めの通知の照会 照会;

    public 通知の印(締めの通知の照会 照会) {
        this.照会 = 照会;
    }

    @Override
    public void postHandle(
            HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView 画面) {
        Optional.ofNullable(画面).ifPresent(表示 -> {
            Object can = 表示.getModel().get("can");
            if (can instanceof Set<?> 使える操作) {
                知らせる(表示, 使える操作);
            }
        });
    }

    private void 知らせる(ModelAndView 表示, Set<?> 使える操作) {
        boolean 承認する = 使える操作.contains(操作.締めの承認.name());
        boolean 申請する = 使える操作.contains(操作.締めの申請.name());
        if (承認する || 申請する) {
            Stream<締めの通知> 承認待ち = Stream.of(承認する).filter(Boolean::booleanValue)
                    .flatMap(_ -> 照会.承認待ち().stream());
            Stream<締めの通知> 差し戻し = Stream.of(申請する).filter(Boolean::booleanValue)
                    .flatMap(_ -> Stream.concat(照会.差し戻し().stream(), 照会.承認().stream()));
            表示.addObject("notices", Stream.concat(承認待ち, 差し戻し).map(通知の欄::通知から作る).toList());
        }
    }
}
