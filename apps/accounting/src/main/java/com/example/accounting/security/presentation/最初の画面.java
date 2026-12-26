package com.example.accounting.security.presentation;

import com.example.accounting.security.application.操作の許可;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.shared.操作を問わない;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

/**
 * 最初の画面。
 * 住所の先頭から入った利用者とログインした利用者を、役割で決まる最初の画面へ移す。
 * 使える画面のない役割の人には、操作の拒否と分けて、そのことを示す。
 */
@Controller
public class 最初の画面 {

    private final 操作の許可 許可;

    public 最初の画面(操作の許可 許可) {
        this.許可 = 許可;
    }

    @操作を問わない
    @GetMapping("/")
    ModelAndView 移す(Principal principal) {
        return 許可.今の利用者(new ログインID(principal.getName()))
                .flatMap(利用者 -> メニュー.使える画面(利用者).stream().findFirst())
                .map(画面 -> new ModelAndView("redirect:" + 画面.住所()))
                .orElseGet(() -> new ModelAndView("security/no-screen", HttpStatus.FORBIDDEN));
    }
}
