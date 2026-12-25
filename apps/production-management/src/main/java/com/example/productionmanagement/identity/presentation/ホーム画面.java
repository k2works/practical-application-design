package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.application.利用者の照会;
import com.example.productionmanagement.identity.domain.利用者;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** ログインした利用者が最初に使う画面（S-01）。役割別のメニューは Bolt 2 で足す。 */
@Controller
public class ホーム画面 {

    private final 利用者の照会 照会;

    public ホーム画面(利用者の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping("/")
    String 表示する(Principal ログイン中, Model model) {
        model.addAttribute("userName", 照会.利用者を探す(ログイン中.getName()).map(利用者::利用者名).orElseThrow());
        return "identity/home";
    }
}
