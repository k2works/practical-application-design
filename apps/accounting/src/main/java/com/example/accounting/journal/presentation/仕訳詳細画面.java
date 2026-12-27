package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.仕訳の詳細;
import com.example.accounting.journal.application.仕訳の詳細の照会;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.必要な操作;
import java.security.Principal;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 仕訳の詳細の画面（S-03）。
 */
@Controller
public class 仕訳詳細画面 {

    private static final DateTimeFormatter 日時の形 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final 仕訳の詳細の照会 照会;
    private final 確認の内容の組み立て 組み立て;

    仕訳詳細画面(仕訳の詳細の照会 照会, 確認の内容の組み立て 組み立て) {
        this.照会 = 照会;
        this.組み立て = 組み立て;
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/journals/{id}")
    String 表示する(@PathVariable("id") int id, Principal principal, Model model) {
        仕訳の詳細 詳細 = 照会.見る(new 仕訳ID(id));
        model.addAttribute("id", id);
        model.addAttribute("draft", 詳細.確定().isEmpty());
        model.addAttribute("journalNumber", 詳細.確定().map(仕訳 -> 仕訳.通し番号().値()).orElse(""));
        model.addAttribute("entryDate", 詳細.内容().日付().値().toString());
        model.addAttribute("description", 詳細.内容().摘要().値());
        model.addAttribute("lines", 組み立て.明細(詳細.内容()));
        model.addAttribute("inputBy", 詳細.入力者().ログインID());
        model.addAttribute("confirmedBy", 詳細.確定().map(仕訳 -> 仕訳.確定().確定者().ログインID()).orElse(""));
        model.addAttribute("confirmedAt", 詳細.確定().map(仕訳 -> 日時の形.format(仕訳.確定().日時())).orElse(""));
        model.addAttribute("loginId", principal.getName());
        return "journal/detail";
    }

    @ExceptionHandler(仕訳の不在.class)
    String 見つからない(仕訳の不在 e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", e.getMessage());
        return "redirect:/journals";
    }
}
