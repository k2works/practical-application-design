package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.仕訳に使う科目の照会;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 仕訳入力の画面（S-02）。
 * 明細の行と合計は、画面の JavaScript が動かす（ADR-007）。
 */
@Controller
public class 仕訳入力画面 {

    private final 仕訳に使う科目の照会 照会;

    public 仕訳入力画面(仕訳に使う科目の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping("/journals/new")
    String 表示する(Principal principal, Model model) {
        model.addAttribute("loginId", principal.getName());
        model.addAttribute("accounts", 照会.選べる科目().値().stream().map(選択肢::科目から作る).toList());
        model.addAttribute("taxCategories", 照会.選べる税区分().値().stream().map(選択肢::税区分から作る).toList());
        return "journal/entry";
    }

    /** 住所の先頭から入った利用者を、最初の画面へ移す。 */
    @GetMapping("/")
    String 最初の画面へ移す() {
        return "redirect:/journals/new";
    }
}
