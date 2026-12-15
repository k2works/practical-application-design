package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.認可の照会;
import com.example.salesmanagement.security.domain.ログインID;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * ログイン後の行き先。使える最初の画面へ進む。
 */
@Controller
public class 入口の画面 {

    private final メニュー 画面のメニュー;
    private final 認可の照会 認可;

    public 入口の画面(メニュー 画面のメニュー, 認可の照会 認可) {
        this.画面のメニュー = 画面のメニュー;
        this.認可 = 認可;
    }

    @GetMapping("/")
    String 開く(Principal 利用者) {
        if (認可.初回設定が必要か(new ログインID(利用者.getName()))) {
            return "redirect:/password";
        }
        return 画面のメニュー.最初の画面().map(パス -> "redirect:" + パス).orElse("security/no-screen");
    }
}
