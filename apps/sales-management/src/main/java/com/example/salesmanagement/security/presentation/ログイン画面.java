package com.example.salesmanagement.security.presentation;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * ログインの画面（S-01）。
 */
@Controller
public class ログイン画面 {

    private final ログインの入力済みの値 入力済みの値;

    public ログイン画面(ログインの入力済みの値 入力済みの値) {
        this.入力済みの値 = 入力済みの値;
    }

    @GetMapping("/login")
    String 表示する(Model model) {
        入力済みの値.取り出す().ifPresent(値 -> {
            model.addAttribute("loginId", 値.loginId());
            model.addAttribute("password", 値.password());
        });
        return "security/login";
    }
}
