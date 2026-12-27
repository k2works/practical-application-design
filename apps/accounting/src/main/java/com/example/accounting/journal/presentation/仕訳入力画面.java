package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.仕訳に使う科目の照会;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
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

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/journals/new")
    String 表示する(Principal principal, Model model) {
        model.addAttribute("loginId", principal.getName());
        model.addAttribute("accounts", 照会.選べる科目().値().stream().map(科目の選択肢::科目から作る).toList());
        model.addAttribute("partners", 照会.選べる取引先().値().stream().map(選択肢::取引先から作る).toList());
        model.addAttribute("products", 照会.選べる製品().値().stream().map(製品の選択肢::製品から作る).toList());
        model.addAttribute("taxCategories", 照会.選べる税区分().値().stream().map(選択肢::税区分から作る).toList());
        return "journal/entry";
    }
}
