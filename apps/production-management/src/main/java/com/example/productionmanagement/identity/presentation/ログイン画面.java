package com.example.productionmanagement.identity.presentation;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** ログインの画面（S-01）。手元とデモ環境だけは、最初の管理者の値を入力しておく（ADR-009）。 */
@Controller
public class ログイン画面 {

    private final boolean 入力しておく;
    private final String 初期パスワード;
    private final デモの利用者 デモの利用者;

    public ログイン画面(
            @Value("${prodmgmt.login.prefill:false}") boolean 入力しておく,
            @Value("${prodmgmt.initial-password.admin:}") String 初期パスワード,
            デモの利用者 デモの利用者) {
        this.入力しておく = 入力しておく;
        this.初期パスワード = 初期パスワード;
        this.デモの利用者 = デモの利用者;
    }

    @GetMapping("/login")
    String 表示する(Model model) {
        if (入力しておく) {
            model.addAttribute("loginId", "admin");
            model.addAttribute("initialPassword", 初期パスワード);
            model.addAttribute("demoUsers", デモの利用者.users());
        }
        return "identity/login";
    }
}
