package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.仕訳の詳細;
import com.example.accounting.journal.application.仕訳の詳細の照会;
import com.example.accounting.journal.application.訂正の経緯;
import com.example.accounting.journal.application.訂正の経緯の照会;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.必要な操作;
import java.security.Principal;
import java.util.Objects;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 仕訳の詳細の画面（S-03）。
 */
@Controller
public class 仕訳詳細画面 {

    private static final DateTimeFormatter 日時の形 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final 仕訳の詳細の照会 照会;
    private final 確認の内容の組み立て 組み立て;

    private final 訂正の経緯の照会 経緯の照会;

    仕訳詳細画面(仕訳の詳細の照会 照会, 確認の内容の組み立て 組み立て, 訂正の経緯の照会 経緯の照会) {
        this.経緯の照会 = 経緯の照会;
        this.照会 = 照会;
        this.組み立て = 組み立て;
    }

    @必要な操作(操作.仕訳の照会)
    @GetMapping("/journals/{id}")
    String 表示する(@PathVariable("id") int id, Principal principal, Model model,
            @SessionAttribute(name = 仕訳一覧画面.戻り先の欄, required = false) String 戻り先) {
        model.addAttribute("backQuery", Objects.toString(戻り先, ""));
        仕訳の詳細 詳細 = 照会.見る(new 仕訳ID(id));
        model.addAttribute("id", id);
        model.addAttribute("draft", 詳細.確定().isEmpty());
        model.addAttribute("journalNumber", 詳細.確定().map(仕訳 -> 仕訳.通し番号().値()).orElse(""));
        内容を載せる(詳細, model);
        model.addAttribute("inputBy", 詳細.入力者().ログインID());
        model.addAttribute("confirmedBy", 詳細.確定().map(仕訳 -> 仕訳.確定().確定者().ログインID()).orElse(""));
        model.addAttribute("confirmedAt", 詳細.確定().map(仕訳 -> 日時の形.format(仕訳.確定().日時())).orElse(""));
        model.addAttribute("loginId", principal.getName());
        経緯を載せる(詳細, model);
        return "journal/detail";
    }

    private void 内容を載せる(仕訳の詳細 詳細, Model model) {
        model.addAttribute("entryDate", 詳細.内容().日付().値().toString());
        model.addAttribute("description", 詳細.内容().摘要().値());
        model.addAttribute("category", 区分の名前(詳細));
        model.addAttribute("lines", 組み立て.明細(詳細.内容()));
    }

    private static String 区分の名前(仕訳の詳細 詳細) {
        return 詳細.確定().map(仕訳 -> 仕訳.分類().区分().name())
                .orElseGet(() -> 詳細.内容().決算整理() ? "決算整理" : "通常");
    }

    private void 経緯を載せる(仕訳の詳細 詳細, Model model) {
        訂正の経緯 経緯 = 経緯の照会.見る(詳細.番号());
        model.addAttribute("correctable", 詳細.確定().isPresent() && 経緯.訂正できる());
        model.addAttribute("copyable", 経緯.複製できる());
        model.addAttribute("corrections", 経緯.古い順().map(訂正の表示::説明から作る).toList());
    }

    @ExceptionHandler(仕訳の不在.class)
    String 見つからない(仕訳の不在 e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", e.getMessage());
        return "redirect:/journals";
    }
}
