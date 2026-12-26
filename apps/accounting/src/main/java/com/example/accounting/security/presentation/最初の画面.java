package com.example.accounting.security.presentation;

import com.example.accounting.security.application.操作の許可;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.shared.操作を問わない;
import java.security.Principal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 最初の画面。
 * 住所の先頭から入った利用者とログインした利用者を、役割で決まる最初の画面へ移す。
 */
@Controller
public class 最初の画面 {

    private final 操作の許可 許可;

    public 最初の画面(操作の許可 許可) {
        this.許可 = 許可;
    }

    @操作を問わない
    @GetMapping("/")
    String 移す(Principal principal) {
        return 許可.今の利用者(new ログインID(principal.getName()))
                .flatMap(利用者 -> メニュー.使える画面(利用者).stream().findFirst())
                .map(画面 -> "redirect:" + 画面.住所())
                .orElseThrow(() -> new AccessDeniedException("使える画面がありません"));
    }
}
