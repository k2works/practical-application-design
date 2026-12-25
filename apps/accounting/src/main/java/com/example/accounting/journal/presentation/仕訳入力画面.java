package com.example.accounting.journal.presentation;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 仕訳入力の画面（S-02）。今は枠だけで、入力は Bolt 5-3 で作る。
 */
@Controller
public class 仕訳入力画面 {

    @GetMapping("/journals/new")
    String 表示する(Principal principal, Model model) {
        model.addAttribute("loginId", principal.getName());
        return "journal/entry";
    }

    /** 住所の先頭から入った利用者を、最初の画面へ移す。 */
    @GetMapping("/")
    String 最初の画面へ移す() {
        return "redirect:/journals/new";
    }
}
