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
}
