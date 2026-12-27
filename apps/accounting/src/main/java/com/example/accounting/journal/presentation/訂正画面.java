package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.訂正の準備;
import com.example.accounting.journal.application.訂正の準備の照会;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.業務ルール違反;
import jakarta.servlet.http.HttpServletResponse;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 仕訳の訂正の画面（S-02）。
 */
@Controller
public class 訂正画面 {

    private final 訂正の準備の照会 照会;
    private final 確認の内容の組み立て 組み立て;
    private final 入力の選択肢 選択肢の一覧;

    訂正画面(訂正の準備の照会 照会, 確認の内容の組み立て 組み立て, 入力の選択肢 選択肢の一覧) {
        this.照会 = 照会;
        this.組み立て = 組み立て;
        this.選択肢の一覧 = 選択肢の一覧;
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/journals/{id}/correction")
    String 表示する(@PathVariable("id") int id, Principal principal, Model model, HttpServletResponse response) {
        model.addAttribute("loginId", principal.getName());
        try {
            return 画面(照会.準備する(new 仕訳ID(id)), model);
        } catch (仕訳の不在 e) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return 開けない(e, model);
        } catch (業務ルール違反 e) {
            response.setStatus(HttpStatus.CONFLICT.value());
            return 開けない(e, model);
        }
    }

    private static String 開けない(業務ルール違反 理由, Model model) {
        model.addAttribute("reason", 理由.getMessage());
        return "journal/unavailable";
    }

    private String 画面(訂正の準備 準備, Model model) {
        model.addAttribute("id", 準備.元().番号().値());
        model.addAttribute("journalNumber", 準備.元().通し番号().値());
        model.addAttribute("originalDate", 準備.元().内容().日付().値().toString());
        model.addAttribute("correctionDate", 準備.日付().値().toString());
        model.addAttribute("description", 準備.元().内容().摘要().値());
        model.addAttribute("originalLines", 組み立て.明細(準備.元().内容()));
        model.addAttribute("sourceLines", 画面の明細.内容から作る(準備.元().内容()));
        選択肢の一覧.載せる(model);
        return "journal/correction";
    }
}
