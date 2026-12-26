package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.application.利用者の照会;
import com.example.productionmanagement.identity.domain.役割;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** ログインした利用者が最初に使う画面（S-01）。役割で使える画面だけを並べる。共用端末は、すぐに仕事の画面へ移す。 */
@Controller
public class ホーム画面 {

    private final 利用者の照会 照会;

    public ホーム画面(利用者の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping("/")
    String 表示する(Authentication ログイン中, Model model) {
        if (認証の情報.共用端末である(ログイン中)) {
            return 認証の情報.役割(ログイン中).値().contains(役割.品質管理課) ? "redirect:/inspections" : "redirect:/work-instructions";
        }
        model.addAttribute("userName", 照会.利用者を探す(ログイン中.getName())
                .map(利用者 -> 利用者.内容().名前().値()).orElseThrow());
        model.addAttribute("passwordChangeable", 認証の情報.パスワードを変えられる(ログイン中));
        return "identity/home";
    }
}
