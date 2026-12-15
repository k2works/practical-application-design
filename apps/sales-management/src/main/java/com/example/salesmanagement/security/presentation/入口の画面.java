package com.example.salesmanagement.security.presentation;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * ログイン後の行き先。使える最初の画面へ進む。
 */
@Controller
public class 入口の画面 {

    private final メニュー 画面のメニュー;

    public 入口の画面(メニュー 画面のメニュー) {
        this.画面のメニュー = 画面のメニュー;
    }

    @GetMapping("/")
    String 開く() {
        return 画面のメニュー.最初の画面().map(パス -> "redirect:" + パス).orElse("security/no-screen");
    }
}
