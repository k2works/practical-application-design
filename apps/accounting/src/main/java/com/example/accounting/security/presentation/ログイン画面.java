package com.example.accounting.security.presentation;

import com.example.accounting.security.domain.ロックの規則;
import com.example.accounting.shared.操作を問わない;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * ログインの画面（S-01）。
 * 開発環境とデモ環境では、利用者 ID とパスワードを入力しておく。
 */
@Controller
public class ログイン画面 {

    private final ログインの入力済みの値 入力済みの値;
    private final ロックの規則 規則;

    public ログイン画面(ログインの入力済みの値 入力済みの値, ロックの規則 規則) {
        this.入力済みの値 = 入力済みの値;
        this.規則 = 規則;
    }

    @操作を問わない
    @GetMapping("/login")
    String 表示する(Model model) {
        model.addAttribute("maxFailures", 規則.回数()).addAttribute("lockMinutes", 規則.長さ().toMinutes());
        入力済みの値.取り出す().ifPresent(値 -> model
                .addAttribute("loginId", 値.loginId())
                .addAttribute("password", 値.password()));
        return "security/login";
    }
}
