package com.example.salesmanagement.security.presentation;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * ログインの画面（S-01）。開発環境とデモ環境では、利用者を選べる。
 */
@Controller
public class ログイン画面 {

    private final ログインの入力済みの値 入力済みの値;
    private final String 最初に選ぶ利用者;

    public ログイン画面(ログインの入力済みの値 入力済みの値,
            @Value("${sales.login.prefill-login-id:}") String 最初に選ぶ利用者) {
        this.入力済みの値 = 入力済みの値;
        this.最初に選ぶ利用者 = 最初に選ぶ利用者;
    }

    @GetMapping("/login")
    String 表示する(Model model) {
        List<ログインの入力済みの値.値> 一覧 = 入力済みの値.一覧();
        一覧.stream()
                .filter(値 -> 値.loginId().equals(最初に選ぶ利用者))
                .findFirst()
                .or(() -> 一覧.stream().findFirst())
                .ifPresent(値 -> {
                    model.addAttribute("loginId", 値.loginId());
                    model.addAttribute("password", 値.password());
                });
        model.addAttribute("accounts", 一覧);
        return "security/login";
    }
}
