package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.期首残高の照会;
import com.example.accounting.journal.application.期首残高の画面の内容;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 期首残高の画面（S-13）。
 */
@Controller
public class 期首残高画面 {

    private final 期首残高の照会 照会;

    期首残高画面(期首残高の照会 照会) {
        this.照会 = 照会;
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/opening-balance")
    String 表示する(Principal principal, Model model) {
        期首残高の画面の内容 内容 = 照会.見る();
        model.addAttribute("loginId", principal.getName());
        model.addAttribute("openingDate", 内容.起票日().map(Object::toString).orElse(null));
        model.addAttribute("rows", 内容.科目().stream().map(期首残高の行の表示::科目から作る).toList());
        model.addAttribute("registeredId", 内容.登録済み().map(仕訳 -> 仕訳.番号().値()).orElse(null));
        model.addAttribute("registeredNumber", 内容.登録済み().map(仕訳 -> 仕訳.通し番号().値()).orElse(null));
        return "journal/opening-balance";
    }
}
