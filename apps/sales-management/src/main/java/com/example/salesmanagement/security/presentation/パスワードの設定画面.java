package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.パスワードの設定;
import com.example.salesmanagement.security.application.認可の照会;
import com.example.salesmanagement.security.domain.パスワード;
import com.example.salesmanagement.security.domain.ログインID;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 初回のパスワードの設定（S-01a）。設定が済むまで、業務の画面は開けない。
 */
@Controller
@RequestMapping("/password")
public class パスワードの設定画面 {

    private static final String 画面 = "security/password";
    private static final String 最初の画面へ = "redirect:/";

    private final パスワードの設定 設定;
    private final 認可の照会 認可;

    public パスワードの設定画面(パスワードの設定 設定, 認可の照会 認可) {
        this.設定 = 設定;
        this.認可 = 認可;
    }

    @GetMapping
    String 表示する(Principal 利用者) {
        return 認可.初回設定が必要か(new ログインID(利用者.getName())) ? 画面 : 最初の画面へ;
    }

    @PostMapping
    String 設定する(Principal 利用者, @RequestParam("password") String 値,
            @RequestParam("confirmation") String 確認, Model model) {
        ログインID ログインID = new ログインID(利用者.getName());
        if (!認可.初回設定が必要か(ログインID)) {
            return 最初の画面へ;
        }
        if (!値.equals(確認)) {
            return 入力し直す(model, "確認の入力が一致しません");
        }
        try {
            設定.設定する(ログインID, new パスワード(ログインID, 値));
        } catch (IllegalArgumentException 理由) {
            return 入力し直す(model, 理由.getMessage());
        }
        return 最初の画面へ;
    }

    private static String 入力し直す(Model model, String 理由) {
        model.addAttribute("error", 理由);
        return 画面;
    }
}
